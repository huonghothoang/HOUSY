package views.admin;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.math.BigDecimal;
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

    private StackPane modalOverlay;

    private Users currentUser;
    private AssetService assetService;
    private UserService userService;
    private List<Users> familyMembers;

    private final Map<String, Integer> tagMap = Map.of(
            "Hoạt động tốt", 6,
            "Cần sửa chữa", 7,
            "Hỏng", 8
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

        ScrollPane mainScroll = new ScrollPane();
        mainScroll.getStyleClass().add("asset-main-scroll");
        mainScroll.setFitToWidth(true);

        VBox mainContainer = new VBox(30);
        mainContainer.setPadding(new Insets(20));
        mainContainer.getStyleClass().add("asset-main-layout");

        mainContainer.getChildren().add(createStatsRow());
        mainContainer.getChildren().add(createChartsRow());
        mainContainer.getChildren().add(createRoomsSection());
        mainContainer.getChildren().add(createDevicesSection());

        mainScroll.setContent(mainContainer);

        modalOverlay = new StackPane();
        modalOverlay.getStyleClass().add("asset-modal-overlay");
        modalOverlay.setVisible(false);

        this.getChildren().addAll(mainScroll, modalOverlay);
        updateDashboardDisplay();
    }

    private void loadDataFromDB() {
        roomMaster.clear();
        deviceMaster.clear();
        List<Rooms> dbRooms = assetService.getAllRooms().stream().filter(r -> r.getHouseId() == currentUser.getHouseId()).collect(Collectors.toList());
        List<Devices> dbDevices = assetService.getAllDevices().stream().filter(d -> d.getHouseId() == currentUser.getHouseId()).collect(Collectors.toList());

        for (Rooms r : dbRooms) {
            String managerName = familyMembers.stream().filter(u -> u.getUserId() == r.getManager()).map(Users::getFullName).findFirst().orElse("Không rõ");
            String status = "Hoạt động tốt";
            for (Map.Entry<String, Integer> entry : tagMap.entrySet()) {
                if (entry.getValue() == r.getTagId()) {
                    status = entry.getKey();
                    break;
                }
            }
            roomMaster.add(new RoomData(r.getRoomId(), r.getRoomName(), r.getLocation(), managerName, status));
        }
        for (Devices d : dbDevices) {
            String status = "Hoạt động tốt";
            for (Map.Entry<String, Integer> entry : tagMap.entrySet()) {
                if (entry.getValue() == d.getTagId()) {
                    status = entry.getKey();
                    break;
                }
            }
            int price = d.getValue() != null ? d.getValue().intValue() : 0;
            deviceMaster.add(new DeviceData(d.getDeviceId(), d.getDeviceName(), d.getDeviceType(), d.getLocation(), d.getOwner(), status, price));
        }
    }

    private HBox createStatsRow() {
        HBox h = new HBox(20);
        h.setAlignment(Pos.CENTER);

        statRoomCount = new Label("0");
        VBox c1 = createStatBox(LanguageManager.get("total.room"), statRoomCount, LanguageManager.get("living.space"));
        c1.getStyleClass().add("asset-stat-room");

        statDeviceCount = new Label("0");
        VBox c2 = createStatBox(LanguageManager.get("device"), statDeviceCount, LanguageManager.get("total.item"));
        c2.getStyleClass().add("asset-stat-device");

        VBox c3 = new VBox(10);
        c3.getStyleClass().addAll("asset-stat-card", "asset-stat-broken");
        Label t3 = new Label(LanguageManager.get("maintenance.required"));
        t3.getStyleClass().add("asset-stat-title");

        statBrokenList = new VBox(5);
        ScrollPane spBroken = new ScrollPane(statBrokenList);
        spBroken.setFitToWidth(true);
        spBroken.setPrefHeight(100);
        spBroken.getStyleClass().add("asset-broken-scroll");

        c3.getChildren().addAll(t3, spBroken);

        HBox.setHgrow(c1, Priority.ALWAYS);
        HBox.setHgrow(c2, Priority.ALWAYS);
        HBox.setHgrow(c3, Priority.ALWAYS);
        c1.setMaxWidth(Double.MAX_VALUE);
        c2.setMaxWidth(Double.MAX_VALUE);
        c3.setMaxWidth(Double.MAX_VALUE);

        h.getChildren().addAll(c1, c2, c3);
        return h;
    }

    private VBox createStatBox(String title, Label valueLabel, String tagText) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.getStyleClass().add("asset-stat-card");

        Label t = new Label(title);
        t.getStyleClass().add("asset-stat-title");

        VBox body = new VBox(5);
        body.setAlignment(Pos.CENTER);

        valueLabel.getStyleClass().add("asset-stat-value");

        Label tg = new Label(tagText);
        tg.getStyleClass().add("asset-stat-tag");

        body.getChildren().addAll(valueLabel, tg);
        card.getChildren().addAll(t, body);
        return card;
    }

    private HBox createChartsRow() {
        HBox h = new HBox(20);
        h.setPrefHeight(350);

        VBox v1 = createChartContainer(LanguageManager.get("device.status"));
        statusChart = new PieChart();
        statusChart.setLabelsVisible(true);
        v1.getChildren().add(statusChart);

        VBox v2 = createChartContainer(LanguageManager.get("device.distribution"));

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel(LanguageManager.get("room"));
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel(LanguageManager.get("quantity"));

        distChart = new BarChart<>(xAxis, yAxis);
        distChart.setLegendVisible(false);
        distChart.setAnimated(false);

        v2.getChildren().add(distChart);

        v1.prefWidthProperty().bind(h.widthProperty().multiply(0.35));
        v2.prefWidthProperty().bind(h.widthProperty().multiply(0.65));

        h.getChildren().addAll(v1, v2);
        return h;
    }

    private VBox createChartContainer(String title) {
        VBox v = new VBox(10);
        v.getStyleClass().add("asset-chart-card");
        Label l = new Label(title);
        l.getStyleClass().add("asset-section-title");
        v.getChildren().add(l);
        VBox.setVgrow(v, Priority.ALWAYS);
        return v;
    }

    private VBox createRoomsSection() {
        VBox section = new VBox(15);
        section.getStyleClass().add("asset-table-section");

        HBox top = new HBox(15);
        top.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label(LanguageManager.get("room.list"));
        title.getStyleClass().add("asset-section-title");

        TextField search = new TextField();
        search.getStyleClass().add("asset-search-field");
        search.setPromptText(LanguageManager.get("search.room"));
        search.textProperty().addListener((obs, old, val) -> filteredRooms.setPredicate(r -> r.getName().toLowerCase().contains(val.toLowerCase())));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnAdd = new Button(LanguageManager.get("add.room"));
        btnAdd.getStyleClass().add("asset-btn-add");
        btnAdd.setOnAction(e -> showRoomModal(null));

        top.getChildren().addAll(title, search, spacer, btnAdd);

        roomTable = new TableView<>();
        roomTable.getStyleClass().add("asset-table");
        roomTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<RoomData, String> cName = new TableColumn<>(LanguageManager.get("room.name"));
        cName.setCellValueFactory(new PropertyValueFactory<>("name"));
        cName.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else { setText(item); setAlignment(Pos.CENTER); }
            }
        });

        TableColumn<RoomData, String> cNote = new TableColumn<>(LanguageManager.get("location"));
        cNote.setCellValueFactory(new PropertyValueFactory<>("note"));
        cNote.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else { setText(item); setAlignment(Pos.CENTER); }
            }
        });

        TableColumn<RoomData, String> cManager = new TableColumn<>(LanguageManager.get("manager"));
        cManager.setCellValueFactory(new PropertyValueFactory<>("manager"));
        cManager.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else { setText(item); setAlignment(Pos.CENTER); }
            }
        });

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

        TableColumn<RoomData, Void> cAction = new TableColumn<>(LanguageManager.get("action"));
        cAction.setCellFactory(param -> new TableCell<>() {
            private final Button edit = new Button("✎");
            private final Button del = new Button("🗑");
            {
                edit.getStyleClass().add("asset-btn-edit");
                del.getStyleClass().add("asset-btn-del");
                edit.setOnAction(e -> showRoomModal(getTableView().getItems().get(getIndex())));
                del.setOnAction(e -> {
                    RoomData target = getTableView().getItems().get(getIndex());
                    if (assetService.deleteRoom(target.getId())) { loadDataFromDB(); updateDashboardDisplay(); }
                });
            }
            @Override protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else {
                    HBox box = new HBox(10, edit, del);
                    box.setAlignment(Pos.CENTER);
                    setGraphic(box);
                }
            }
        });

        roomTable.getColumns().forEach(col -> col.setReorderable(false));

        roomTable.getColumns().addAll(cName, cNote, cManager, cStatus, cAction);
        roomTable.setItems(filteredRooms);
        section.getChildren().addAll(top, roomTable);
        return section;
    }

    private VBox createDevicesSection() {
        VBox section = new VBox(15);
        section.getStyleClass().add("asset-table-section");

        HBox top = new HBox(15);
        top.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label(LanguageManager.get("home.appliance"));
        title.getStyleClass().add("asset-section-title");

        TextField search = new TextField();
        search.getStyleClass().add("asset-search-field");
        search.setPromptText(LanguageManager.get("search.device"));
        search.textProperty().addListener((obs, old, val) -> filteredDevices.setPredicate(d -> d.getName().toLowerCase().contains(val.toLowerCase())));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnAdd = new Button(LanguageManager.get("device.name"));
        btnAdd.getStyleClass().add("asset-btn-add");
        btnAdd.setOnAction(e -> showDeviceModal(null));

        top.getChildren().addAll(title, search, spacer, btnAdd);

        deviceTable = new TableView<>();
        deviceTable.getStyleClass().add("asset-table");
        deviceTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<DeviceData, String> cName = new TableColumn<>(LanguageManager.get("device.name"));
        cName.setCellValueFactory(new PropertyValueFactory<>("name"));
        cName.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else { setText(item); setAlignment(Pos.CENTER); }
            }
        });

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
                else {
                    setText(String.format("%, d", item));
                    setAlignment(Pos.CENTER);
                }
            }
        });

        TableColumn<DeviceData, Void> cAction = new TableColumn<>(LanguageManager.get("action"));
        cAction.setCellFactory(param -> new TableCell<>() {
            private final Button edit = new Button("✎");
            private final Button del = new Button("🗑");
            {
                edit.getStyleClass().add("asset-btn-edit");
                del.getStyleClass().add("asset-btn-del");
                edit.setOnAction(e -> showDeviceModal(getTableView().getItems().get(getIndex())));
                del.setOnAction(e -> {
                    DeviceData target = getTableView().getItems().get(getIndex());
                    if (assetService.deleteDevice(target.getId())) { loadDataFromDB(); updateDashboardDisplay(); }
                });
            }
            @Override protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else {
                    HBox box = new HBox(10, edit, del);
                    box.setAlignment(Pos.CENTER);
                    setGraphic(box);
                }
            }
        });

        deviceTable.getColumns().forEach(col -> col.setReorderable(false));

        deviceTable.getColumns().addAll(cName, cRoom, cStatus, cPrice, cAction);
        deviceTable.setItems(filteredDevices);
        section.getChildren().addAll(top, deviceTable);
        return section;
    }

    private void showRoomModal(RoomData target) {
        VBox card = new VBox(15);
        card.getStyleClass().add("asset-modal-card");
        card.setMaxSize(400, 550);

        Label title = new Label(target == null ? LanguageManager.get("add.room") : LanguageManager.get("edit.room"));
        title.getStyleClass().add("asset-modal-title");

        TextField name = new TextField(target != null ? target.getName() : "");
        name.getStyleClass().add("asset-modal-field");
        name.setPromptText(LanguageManager.get("room.name"));

        TextField note = new TextField(target != null ? target.getNote() : "");
        note.getStyleClass().add("asset-modal-field");
        note.setPromptText(LanguageManager.get("location.or.note"));

        ComboBox<String> managerBox = new ComboBox<>(FXCollections.observableArrayList(familyMembers.stream().map(Users::getFullName).collect(Collectors.toList())));
        managerBox.getStyleClass().add("asset-modal-combo");
        managerBox.setValue(target != null ? target.getManager() : (familyMembers.isEmpty() ? "" : familyMembers.get(0).getFullName()));
        managerBox.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> status = new ComboBox<>(FXCollections.observableArrayList("Hoạt động tốt", "Cần sửa chữa", "Hỏng"));
        status.getStyleClass().add("asset-modal-combo");
        status.setConverter(new StringConverter<String>() {
            @Override
            public String toString(String s) {
                if (s == null) return "";
                if (s.equals("Hoạt động tốt")) return LanguageManager.get("operational");
                if (s.equals("Cần sửa chữa")) return LanguageManager.get("need.repair");
                if (s.equals("Hỏng")) return LanguageManager.get("broken");
                return s;
            }
            @Override public String fromString(String s) { return s; }
        });
        status.setValue(target != null ? target.getStatus() : "Hoạt động tốt");
        status.setMaxWidth(Double.MAX_VALUE);

        Button btnSave = new Button(LanguageManager.get("confirm"));
        btnSave.getStyleClass().add("asset-btn-confirm");
        btnSave.setMaxWidth(Double.MAX_VALUE);
        btnSave.setOnAction(e -> {
            String inputName = name.getText().trim();
            if (inputName.isEmpty()) return;

            boolean isDuplicate = roomMaster.stream()
                    .anyMatch(r -> r.getName().equalsIgnoreCase(inputName) && (target == null || r.getId() != target.getId()));

            if (isDuplicate) {
                showValidationError(LanguageManager.get("duplicate.error"), LanguageManager.get("room.existed"));
                return;
            }

            int managerId = familyMembers.stream().filter(u -> u.getFullName().equals(managerBox.getValue())).map(Users::getUserId).findFirst().orElse(currentUser.getUserId());
            Rooms room = new Rooms();
            room.setHouseId(currentUser.getHouseId());
            room.setRoomName(inputName);
            room.setLocation(note.getText().trim());
            room.setManager(managerId);
            room.setTagId(tagMap.getOrDefault(status.getValue(), 6));

            if (target == null) assetService.addRoom(room);
            else { room.setRoomId(target.getId()); assetService.updateRoom(room); }

            loadDataFromDB();
            updateDashboardDisplay();
            hideModal();
        });

        Button btnCancel = new Button(LanguageManager.get("cancel"));
        btnCancel.getStyleClass().add("asset-btn-cancel");
        btnCancel.setMaxWidth(Double.MAX_VALUE);
        btnCancel.setOnAction(e -> hideModal());

        Label l1 = new Label(LanguageManager.get("room.name")); l1.getStyleClass().add("asset-modal-label");
        Label l2 = new Label(LanguageManager.get("location")); l2.getStyleClass().add("asset-modal-label");
        Label l3 = new Label(LanguageManager.get("manager")); l3.getStyleClass().add("asset-modal-label");
        Label l4 = new Label(LanguageManager.get("status")); l4.getStyleClass().add("asset-modal-label");

        card.getChildren().addAll(title, l1, name, l2, note, l3, managerBox, l4, status, btnSave, btnCancel);
        displayModal(card);
    }

    private void showValidationError(String errorTitle, String errorMsg) {
        VBox card = new VBox(15);
        card.getStyleClass().add("asset-modal-card");
        card.setMaxSize(360, 220);
        card.setPadding(new Insets(30));
        card.setAlignment(Pos.CENTER);

        Label t = new Label(errorTitle);
        t.getStyleClass().add("asset-modal-title");

        Label m = new Label(errorMsg);
        m.setStyle("-fx-text-fill: #ef4444; -fx-font-weight: bold; -fx-text-alignment: center;");
        m.setWrapText(true);

        Button b = new Button(LanguageManager.get("close"));
        b.getStyleClass().add("asset-btn-cancel");
        b.setMaxWidth(Double.MAX_VALUE);
        b.setOnAction(e -> {
            modalOverlay.getChildren().remove(card);
            if (modalOverlay.getChildren().isEmpty()) {
                modalOverlay.setVisible(false);
            }
        });

        card.getChildren().addAll(t, m, b);
        modalOverlay.getChildren().add(card);
        modalOverlay.setVisible(true);
    }

    private void showDeviceModal(DeviceData target) {
        VBox card = new VBox(15);
        card.getStyleClass().add("asset-modal-card");
        card.setMaxSize(400, 650);

        Label title = new Label(target == null ? LanguageManager.get("add.device") : LanguageManager.get("edit.device"));
        title.getStyleClass().add("asset-modal-title");

        TextField name = new TextField(target != null ? target.getName() : "");
        name.getStyleClass().add("asset-modal-field");
        name.setPromptText(LanguageManager.get("device.name"));

        TextField type = new TextField(target != null ? target.getType() : "");
        type.getStyleClass().add("asset-modal-field");
        type.setPromptText(LanguageManager.get("device.type"));

        ComboBox<RoomData> roomBox = new ComboBox<>(roomMaster);
        roomBox.getStyleClass().add("asset-modal-combo");
        roomBox.setMaxWidth(Double.MAX_VALUE);
        roomBox.setPromptText(LanguageManager.get("select.room"));
        roomBox.setValue(target != null ? roomMaster.stream().filter(r -> r.getId() == target.getRoomId()).findFirst().orElse(null) : null);

        TextField price = new TextField(target != null ? String.valueOf(target.getPrice()) : "0");
        price.getStyleClass().add("asset-modal-field");

        ComboBox<String> status = new ComboBox<>(FXCollections.observableArrayList("Hoạt động tốt", "Cần sửa chữa", "Hỏng"));
        status.getStyleClass().add("asset-modal-combo");
        status.setMaxWidth(Double.MAX_VALUE);
        status.setConverter(new StringConverter<String>() {
            @Override
            public String toString(String s) {
                if (s == null) return "";
                if (s.equals("Hoạt động tốt")) return LanguageManager.get("operational");
                if (s.equals("Cần sửa chữa")) return LanguageManager.get("need.repair");
                if (s.equals("Hỏng")) return LanguageManager.get("broken");
                return s;
            }
            @Override public String fromString(String s) { return s; }
        });
        status.setValue(target != null ? target.getStatus() : "Hoạt động tốt");

        Button btnSave = new Button(LanguageManager.get("confirm"));
        btnSave.getStyleClass().add("asset-btn-confirm");
        btnSave.setMaxWidth(Double.MAX_VALUE);
        btnSave.setOnAction(e -> {
            if (name.getText().trim().isEmpty() || roomBox.getValue() == null) return;
            int p = 0; try { p = Integer.parseInt(price.getText()); } catch (Exception ex) { p = 0; }

            Devices device = new Devices();
            device.setHouseId(currentUser.getHouseId());
            device.setDeviceName(name.getText().trim());
            device.setDeviceType(type.getText().trim());
            device.setLocation(roomBox.getValue().getId());
            device.setOwner("Cả nhà");
            device.setTagId(tagMap.getOrDefault(status.getValue(), 6));
            device.setValue(new BigDecimal(p));

            if (target == null) assetService.addDevice(device);
            else { device.setDeviceId(target.getId()); assetService.updateDevice(device); }

            loadDataFromDB();
            updateDashboardDisplay();
            hideModal();
        });

        Button btnCancel = new Button(LanguageManager.get("cancel"));
        btnCancel.getStyleClass().add("asset-btn-cancel");
        btnCancel.setMaxWidth(Double.MAX_VALUE);
        btnCancel.setOnAction(e -> hideModal());

        Label l1 = new Label(LanguageManager.get("device.name")); l1.getStyleClass().add("asset-modal-label");
        Label l2 = new Label(LanguageManager.get("type")); l2.getStyleClass().add("asset-modal-label");
        Label l3 = new Label(LanguageManager.get("room")); l3.getStyleClass().add("asset-modal-label");
        Label l4 = new Label(LanguageManager.get("price")); l4.getStyleClass().add("asset-modal-label");
        Label l5 = new Label(LanguageManager.get("status")); l5.getStyleClass().add("asset-modal-label");

        card.getChildren().addAll(title, l1, name, l2, type, l3, roomBox, l4, price, l5, status, btnSave, btnCancel);
        displayModal(card);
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
                Label l = new Label("• " + LanguageManager.get("room") + ": " + r.getName() + " (" + localizedStatus + ")");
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
        statusChart.setData(FXCollections.observableArrayList(
                new PieChart.Data(LanguageManager.get("operational"), ok),
                new PieChart.Data(LanguageManager.get("need.repair"), rep),
                new PieChart.Data(LanguageManager.get("broken"), fail)
        ));

        CategoryAxis xAxis = (CategoryAxis) distChart.getXAxis();

        ObservableList<String> categories = FXCollections.observableArrayList();
        roomMaster.forEach(r -> categories.add(r.getName()));
        xAxis.setCategories(categories);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName(LanguageManager.get("device"));
        for (RoomData r : roomMaster) {
            long count = deviceMaster.stream().filter(d -> d.getRoomId() == r.getId()).count();
            series.getData().add(new XYChart.Data<>(r.getName(), count));
        }

        distChart.getData().setAll(series);
    }

    private void displayModal(VBox content) {
        modalOverlay.getChildren().setAll(content);
        modalOverlay.setAlignment(Pos.CENTER);
        modalOverlay.setVisible(true);
    }

    private void hideModal() { modalOverlay.setVisible(false); }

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
        public String getType() { return type; }
        public int getRoomId() { return roomId; }
        public String getStatus() { return status; }
        public int getPrice() { return price; }
    }
}