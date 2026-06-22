package views.member;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import models.Users;
import models.Rooms;
import models.Devices;
import services.AssetService;
import services.LanguageManager;
import services.UserService;

public class Assets extends StackPane {

    private ObservableList<RoomData> roomMaster = FXCollections.observableArrayList();
    private ObservableList<DeviceData> deviceMaster = FXCollections.observableArrayList();
    private FilteredList<RoomData> filteredRooms;
    private FilteredList<DeviceData> filteredDevices;

    private TableView<RoomData> roomTable;
    private TableView<DeviceData> deviceTable;

    private Label statRoomCount, statDeviceCount;
    private VBox statBrokenList;
    private PieChart statusChart;
    private BarChart<String, Number> distChart;

    private Users currentUser;
    private AssetService assetService;
    private UserService userService;
    private List<Users> familyMembers;

    private final Map<Integer, String> tagToStatusMap = Map.of(
            6, "Hoạt động tốt",
            7, "Cần sửa chữa",
            8, "Hỏng"
    );

    public Assets(Users currentUser) {
        this.currentUser = currentUser;
        this.assetService = new AssetService();
        this.userService = new UserService();
        this.familyMembers = userService.getFamilyMembers(currentUser.getHouseId());

        this.getStyleClass().add("asset-root-container");

        loadDataFromDB();

        filteredRooms = new FilteredList<>(roomMaster, p -> true);
        filteredDevices = new FilteredList<>(deviceMaster, p -> true);

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.getStyleClass().add("asset-main-scroll");
        scrollPane.setFitToWidth(true);

        VBox mainContainer = new VBox(35);
        mainContainer.setPadding(new Insets(30));
        mainContainer.getStyleClass().add("asset-main-layout");

        mainContainer.getChildren().add(createStatsRow());
        mainContainer.getChildren().add(createChartsRow());
        mainContainer.getChildren().add(createRoomsSection());
        mainContainer.getChildren().add(createDevicesSection());

        scrollPane.setContent(mainContainer);
        this.getChildren().add(scrollPane);

        updateDashboardDisplay();
    }

    private void loadDataFromDB() {
        roomMaster.clear();
        deviceMaster.clear();
        List<Rooms> dbRooms = assetService.getAllRooms().stream().filter(r -> r.getHouseId() == currentUser.getHouseId()).collect(Collectors.toList());
        List<Devices> dbDevices = assetService.getAllDevices().stream().filter(d -> d.getHouseId() == currentUser.getHouseId()).collect(Collectors.toList());

        for (Rooms r : dbRooms) {
            String managerName = familyMembers.stream().filter(u -> u.getUserId() == r.getManager()).map(Users::getFullName).findFirst().orElse("Không rõ");
            String status = tagToStatusMap.getOrDefault(r.getTagId(), "Hoạt động tốt");
            roomMaster.add(new RoomData(r.getRoomId(), r.getRoomName(), r.getLocation(), managerName, status));
        }
        for (Devices d : dbDevices) {
            String status = tagToStatusMap.getOrDefault(d.getTagId(), "Hoạt động tốt");
            int price = d.getValue() != null ? d.getValue().intValue() : 0;
            deviceMaster.add(new DeviceData(d.getDeviceId(), d.getDeviceName(), d.getDeviceType(), d.getLocation(), d.getOwner(), status, price));
        }
    }

    private HBox createStatsRow() {
        HBox h = new HBox(25);
        h.setAlignment(Pos.CENTER);

        VBox c1 = createStatBox(LanguageManager.get("total.room"), "statRoomCount", LanguageManager.get("living.space"));
        c1.getStyleClass().add("asset-stat-room");

        VBox c2 = createStatBox(LanguageManager.get("device"), "statDeviceCount", LanguageManager.get("total.device"));
        c2.getStyleClass().add("asset-stat-device");

        VBox c3 = new VBox(15);
        c3.getStyleClass().addAll("asset-stat-card", "asset-stat-broken");
        c3.setPadding(new Insets(20));

        Label t3 = new Label(LanguageManager.get("maintenance.required"));
        t3.getStyleClass().add("asset-stat-title");

        statBrokenList = new VBox(10);
        ScrollPane spBroken = new ScrollPane(statBrokenList);
        spBroken.setFitToWidth(true);
        spBroken.setPrefHeight(100);
        spBroken.getStyleClass().add("asset-broken-scroll");

        c3.getChildren().addAll(t3, spBroken);

        HBox.setHgrow(c1, Priority.ALWAYS);
        HBox.setHgrow(c2, Priority.ALWAYS);
        HBox.setHgrow(c3, Priority.ALWAYS);

        statRoomCount = (Label) c1.lookup("#statRoomCount");
        statDeviceCount = (Label) c2.lookup("#statDeviceCount");

        h.getChildren().addAll(c1, c2, c3);
        return h;
    }

    private VBox createStatBox(String title, String id, String tagText) {
        VBox card = new VBox(15);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(25));
        card.getStyleClass().add("asset-stat-card");

        Label t = new Label(title);
        t.getStyleClass().add("asset-stat-title");

        Label v = new Label("0");
        v.setId(id);
        v.getStyleClass().add("asset-stat-value");

        Label tg = new Label(tagText);
        tg.getStyleClass().add("asset-stat-tag");

        card.getChildren().addAll(t, v, tg);
        return card;
    }

    private HBox createChartsRow() {
        HBox h = new HBox(30);
        h.setPrefHeight(380);

        VBox v1 = createChartContainer(LanguageManager.get("device.status"));
        statusChart = new PieChart();
        statusChart.setLabelsVisible(true);
        v1.getChildren().add(statusChart);

        VBox v2 = createChartContainer(LanguageManager.get("device.distribution"));
        distChart = new BarChart<>(new CategoryAxis(), new NumberAxis());
        distChart.setLegendVisible(false);
        distChart.setAnimated(false);
        v2.getChildren().add(distChart);

        v1.prefWidthProperty().bind(h.widthProperty().multiply(0.4));
        v2.prefWidthProperty().bind(h.widthProperty().multiply(0.6));

        h.getChildren().addAll(v1, v2);
        return h;
    }

    private VBox createChartContainer(String title) {
        VBox v = new VBox(15);
        v.getStyleClass().add("asset-chart-card");
        v.setPadding(new Insets(25));
        Label l = new Label(title);
        l.getStyleClass().add("asset-section-title");
        v.getChildren().add(l);
        VBox.setVgrow(v, Priority.ALWAYS);
        return v;
    }

    private VBox createRoomsSection() {
        VBox section = new VBox(20);
        section.getStyleClass().add("asset-table-section");
        section.setPadding(new Insets(25));

        HBox top = new HBox(20);
        top.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label(LanguageManager.get("room.list"));
        title.getStyleClass().add("asset-section-title");

        TextField search = new TextField();
        search.getStyleClass().add("asset-search-field");
        search.setPromptText(LanguageManager.get("search.room"));
        search.textProperty().addListener((obs, old, val) -> filteredRooms.setPredicate(r -> r.getName().toLowerCase().contains(val.toLowerCase())));

        top.getChildren().addAll(title, search);

        roomTable = new TableView<>();
        roomTable.getStyleClass().add("asset-table");
        roomTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        roomTable.setPrefHeight(280);

        TableColumn<RoomData, String> cName = createCol(LanguageManager.get("room.name"), "name");
        TableColumn<RoomData, String> cLoc = createCol(LanguageManager.get("location"), "note");
        TableColumn<RoomData, String> cManager = createCol(LanguageManager.get("manager"), "manager");
        TableColumn<RoomData, String> cStatus = new TableColumn<>(LanguageManager.get("status"));
        cStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        cStatus.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setGraphic(null);
                else {
                    String s = item;
                    if (s.equals("Hoạt động tốt")) s = LanguageManager.get("operational");
                    else if (s.equals("Cần sửa chữa")) s = LanguageManager.get("need.repair");
                    else if (s.equals("Hỏng")) s = LanguageManager.get("broken");
                    Label lbl = new Label(s);
                    lbl.getStyleClass().add("asset-status-cell");
                    if (item.equals("Hoạt động tốt")) lbl.setStyle("-fx-text-fill: #22c55e;");
                    else lbl.setStyle("-fx-text-fill: #ef4444;");
                    setGraphic(lbl);
                    setAlignment(Pos.CENTER);
                }
            }
        });

        roomTable.getColumns().addAll(cName, cLoc, cManager, cStatus);
        roomTable.setItems(filteredRooms);
        section.getChildren().addAll(top, roomTable);
        return section;
    }

    private VBox createDevicesSection() {
        VBox section = new VBox(20);
        section.getStyleClass().add("asset-table-section");
        section.setPadding(new Insets(25));

        HBox top = new HBox(20);
        top.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label(LanguageManager.get("home.appliance"));
        title.getStyleClass().add("asset-section-title");

        TextField search = new TextField();
        search.getStyleClass().add("asset-search-field");
        search.setPromptText(LanguageManager.get("search.device"));
        search.textProperty().addListener((obs, old, val) -> filteredDevices.setPredicate(d -> d.getName().toLowerCase().contains(val.toLowerCase())));

        top.getChildren().addAll(title, search);

        deviceTable = new TableView<>();
        deviceTable.getStyleClass().add("asset-table");
        deviceTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        deviceTable.setPrefHeight(300);

        TableColumn<DeviceData, String> cName = createCol(LanguageManager.get("device.name"), "name");
        TableColumn<DeviceData, String> cRoom = new TableColumn<>(LanguageManager.get("room"));
        cRoom.setCellValueFactory(cellData -> {
            RoomData r = roomMaster.stream().filter(x -> x.getId() == cellData.getValue().getRoomId()).findFirst().orElse(null);
            return new javafx.beans.property.SimpleStringProperty(r != null ? r.getName() : "---");
        });
        cRoom.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else { setText(item); setAlignment(Pos.CENTER); }
            }
        });

        TableColumn<DeviceData, String> cStatus = new TableColumn<>(LanguageManager.get("status"));
        cStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        cStatus.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setGraphic(null);
                else {
                    String s = item;
                    if (s.equals("Hoạt động tốt")) s = LanguageManager.get("operational");
                    else if (s.equals("Cần sửa chữa")) s = LanguageManager.get("need.repair");
                    else if (s.equals("Hỏng")) s = LanguageManager.get("broken");
                    Label lbl = new Label(s);
                    lbl.getStyleClass().add("asset-status-cell");
                    if (item.equals("Hoạt động tốt")) lbl.setStyle("-fx-text-fill: #22c55e;");
                    else lbl.setStyle("-fx-text-fill: #ef4444;");
                    setGraphic(lbl);
                    setAlignment(Pos.CENTER);
                }
            }
        });

        TableColumn<DeviceData, Integer> cPrice = new TableColumn<>(LanguageManager.get("price"));
        cPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        cPrice.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else { setText(String.format("%, d VND", item)); setAlignment(Pos.CENTER); }
            }
        });

        deviceTable.getColumns().addAll(cName, cRoom, cStatus, cPrice);
        deviceTable.setItems(filteredDevices);
        section.getChildren().addAll(top, deviceTable);
        return section;
    }

    private <T> TableColumn<T, String> createCol(String title, String property) {
        TableColumn<T, String> col = new TableColumn<>(title);
        col.setCellValueFactory(new PropertyValueFactory<>(property));
        col.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else { setText(item); setAlignment(Pos.CENTER); }
            }
        });
        return col;
    }

    private void updateDashboardDisplay() {
        statRoomCount.setText(String.valueOf(roomMaster.size()));
        statDeviceCount.setText(String.valueOf(deviceMaster.size()));

        statBrokenList.getChildren().clear();
        for (RoomData r : roomMaster) {
            if (!r.getStatus().equals("Hoạt động tốt")) {
                String localizedStatus = r.getStatus();
                if (localizedStatus.equals("Cần sửa chữa")) localizedStatus = LanguageManager.get("need.repair");
                else if (localizedStatus.equals("Hỏng")) localizedStatus = LanguageManager.get("broken");
                Label l = new Label("• " + LanguageManager.get("room") +": " + r.getName() + " (" + localizedStatus + ")");
                l.getStyleClass().add("asset-broken-item");
                statBrokenList.getChildren().add(l);
            }
        }
        for (DeviceData d : deviceMaster) {
            if (!d.getStatus().equals("Hoạt động tốt")) {
                String localizedStatus = d.getStatus();
                if (localizedStatus.equals("Cần sửa chữa")) localizedStatus = LanguageManager.get("need.repair");
                else if (localizedStatus.equals("Hỏng")) localizedStatus = LanguageManager.get("broken");
                Label l = new Label("• " + d.getName() + " (" + localizedStatus + ")");
                l.getStyleClass().add("asset-broken-item");
                statBrokenList.getChildren().add(l);
            }
        }

        long ok = deviceMaster.stream().filter(d -> d.getStatus().equals("Hoạt động tốt")).count();
        long rep = deviceMaster.stream().filter(d -> d.getStatus().equals("Cần sửa chữa")).count();
        long fail = deviceMaster.stream().filter(d -> d.getStatus().equals("Hỏng")).count();
        statusChart.setData(FXCollections.observableArrayList(new PieChart.Data(LanguageManager.get("good"), ok), new PieChart.Data(LanguageManager.get("chart.repair"), rep), new PieChart.Data(LanguageManager.get("broken"), fail)));

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (RoomData r : roomMaster) {
            long count = deviceMaster.stream().filter(d -> d.getRoomId() == r.getId()).count();
            series.getData().add(new XYChart.Data<>(r.getName(), count));
        }
        distChart.getData().setAll(series);
    }

    public static class RoomData {
        private int id; private String name, note, manager, status;
        public RoomData(int id, String n, String nt, String m, String s) { this.id = id; this.name = n; this.note = nt; this.manager = m; this.status = s; }
        public int getId() { return id; }
        public String getName() { return name; }
        public String getNote() { return note; }
        public String getManager() { return manager; }
        public String getStatus() { return status; }
        @Override public String toString() { return name; }
    }

    public static class DeviceData {
        private int id, roomId, price; private String name, type, owner, status;
        public DeviceData(int id, String n, String t, int r, String o, String s, int p) { this.id = id; this.name = n; this.type = t; this.roomId = r; this.owner = o; this.status = s; this.price = p; }
        public int getId() { return id; }
        public String getName() { return name; }
        public int getRoomId() { return roomId; }
        public String getStatus() { return status; }
        public int getPrice() { return price; }
    }
}