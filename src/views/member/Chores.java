package views.member;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.util.StringConverter;

import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

import models.Users;
import models.Tags;
import services.ChoreService;
import services.LanguageManager;
import services.UserService;
import dao.UsersDAO;

public class Chores extends StackPane {

    private TableView<ChoreData> table;
    private ObservableList<ChoreData> masterData = FXCollections.observableArrayList();
    private FilteredList<ChoreData> filteredData;

    private TextField searchField;
    private ComboBox<String> sortCombo, typeFilter, statusFilter;
    private StackPane modalOverlay;

    private Users currentUser;
    private ChoreService choreService;
    private UserService userService;
    private UsersDAO usersDAO;

    public Chores(Users currentUser) {
        this.currentUser = currentUser;
        this.choreService = new ChoreService();
        this.userService = new UserService();
        this.usersDAO = new UsersDAO();

        this.getStyleClass().add("chore-root-container");

        loadDataFromDB();
        filteredData = new FilteredList<>(masterData, p -> true);

        VBox mainLayout = new VBox(25);
        mainLayout.getStyleClass().add("chore-main-layout");
        mainLayout.setPadding(new Insets(30));

        VBox topBar = createTopBar();

        createTable();
        VBox tableWrapper = new VBox(table);
        tableWrapper.getStyleClass().add("chore-table-wrapper");
        VBox.setVgrow(tableWrapper, Priority.ALWAYS);

        mainLayout.getChildren().addAll(topBar, tableWrapper);

        modalOverlay = new StackPane();
        modalOverlay.getStyleClass().add("chore-modal-overlay");
        modalOverlay.setVisible(false);

        this.getChildren().addAll(mainLayout, modalOverlay);
    }

    private void loadDataFromDB() {
        masterData.clear();
        List<models.Chores> dbChores = choreService.getAllChores();
        List<Tags> tags = choreService.getChoreCategories();

        for (models.Chores c : dbChores) {
            if (c.getReceiverId() == currentUser.getUserId()) {
                String tagName = tags.stream()
                        .filter(t -> t.getTagId() == c.getTagId())
                        .map(Tags::getTagName)
                        .findFirst().orElse("Khác");

                String receiverName = currentUser.getFullName();
                String senderName = "Không rõ";
                Users senderUser = usersDAO.selectById(c.getDeliverId());
                if (senderUser != null) senderName = senderUser.getFullName();

                String created = c.getStartAt() != null ? c.getStartAt().toLocalDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : "";
                String deadline = c.getFinishAt() != null ? c.getFinishAt().toLocalDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : "";

                String name = c.getChoreName();
                String desc = "";
                if (name != null && name.contains("|||")) {
                    String[] parts = name.split("\\|\\|\\|");
                    name = parts[0];
                    if (parts.length > 1) desc = parts[1];
                }

                masterData.add(new ChoreData(
                        c.getChoreId(), created, name, tagName, c.getLocation(),
                        senderName, receiverName, deadline, c.getStatus(), desc
                ));
            }
        }
    }

    private VBox createTopBar() {
        VBox container = new VBox(20);
        container.getStyleClass().add("chore-top-container");

        HBox topRow = new HBox();
        topRow.getStyleClass().add("chore-header-row");
        topRow.setAlignment(Pos.CENTER_LEFT);

        HBox titleBox = new HBox(15);
        titleBox.getStyleClass().add("chore-title-box");
        titleBox.setAlignment(Pos.CENTER_LEFT);

        VBox texts = new VBox(5);
        Label t1 = new Label(LanguageManager.get("my.task"));
        t1.getStyleClass().add("chore-header-title");
        Label t2 = new Label(LanguageManager.get("list.assigned.task"));
        t2.getStyleClass().add("chore-header-subtitle");
        texts.getChildren().addAll(t1, t2);

        Text icon = new Text("📋");
        icon.getStyleClass().add("chore-header-icon");
        titleBox.getChildren().addAll(icon, texts);

        topRow.getChildren().add(titleBox);

        HBox filterRow = new HBox(15);
        filterRow.getStyleClass().add("chore-filter-row");
        filterRow.setAlignment(Pos.CENTER_LEFT);

        searchField = new TextField();
        searchField.getStyleClass().add("chore-search-field");
        searchField.setPromptText(LanguageManager.get("search.task"));
        HBox.setHgrow(searchField, Priority.ALWAYS);
        searchField.textProperty().addListener((obs, old, newVal) -> applyFilters());

        sortCombo = new ComboBox<>(FXCollections.observableArrayList("Mới nhất", "Cũ nhất", "Tên (A-Z)", "Hạn chót"));
        sortCombo.getStyleClass().add("chore-filter-combo");
        sortCombo.setPromptText(LanguageManager.get("sort"));
        sortCombo.setConverter(new StringConverter<String>() {
            @Override
            public String toString(String s) {
                if (s == null) return "";
                if (s.equals("Mới nhất")) return LanguageManager.get("newest");
                if (s.equals("Cũ nhất")) return LanguageManager.get("oldest");
                if (s.equals("Tên (A-Z)")) return LanguageManager.get("A_Z");
                if (s.equals("Hạn chót")) return LanguageManager.get("deadline");
                return s;
            }
            @Override public String fromString(String s) { return s; }
        });
        sortCombo.setOnAction(e -> applySort());

        typeFilter = new ComboBox<>(FXCollections.observableArrayList("Tất cả loại", "Vệ sinh", "Quan hệ", "Sắm sửa", "Sửa chữa", "Nấu nướng", "Khác"));
        typeFilter.getStyleClass().add("chore-filter-combo");
        typeFilter.setValue("Tất cả loại");
        typeFilter.setConverter(new StringConverter<String>() {
            @Override
            public String toString(String s) {
                if (s == null) return "";
                if (s.equals("Tất cả loại")) return LanguageManager.get("all.category");
                if (s.equals("Vệ sinh")) return LanguageManager.get("cleaning");
                if (s.equals("Quan hệ")) return LanguageManager.get("relation");
                if (s.equals("Sắm sửa")) return LanguageManager.get("shopping.chore");
                if (s.equals("Sửa chữa")) return LanguageManager.get("maintenance");
                if (s.equals("Nấu nướng")) return LanguageManager.get("cooking");
                if (s.equals("Khác")) return LanguageManager.get("other");
                return s;
            }
            @Override public String fromString(String s) { return s; }
        });
        typeFilter.setOnAction(e -> applyFilters());

        statusFilter = new ComboBox<>(FXCollections.observableArrayList("Tất cả trạng thái", "Chưa làm", "Hoàn thành"));
        statusFilter.getStyleClass().add("chore-filter-combo");
        statusFilter.setValue("Tất cả trạng thái");
        statusFilter.setConverter(new StringConverter<String>() {
            @Override
            public String toString(String s) {
                if (s == null) return "";
                if (s.equals("Tất cả trạng thái")) return LanguageManager.get("status");
                if (s.equals("Chưa làm")) return LanguageManager.get("pending");
                if (s.equals("Hoàn thành")) return LanguageManager.get("done");
                return s;
            }
            @Override public String fromString(String s) { return s; }
        });
        statusFilter.setOnAction(e -> applyFilters());

        filterRow.getChildren().addAll(searchField, sortCombo, typeFilter, statusFilter);
        container.getChildren().addAll(topRow, filterRow);
        return container;
    }

    private void createTable() {
        table = new TableView<>();
        table.getStyleClass().add("chore-table");
        table.setItems(filteredData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<ChoreData, Boolean> colDone = new TableColumn<>(LanguageManager.get("done"));
        colDone.getStyleClass().add("chore-col-center");
        colDone.setCellValueFactory(new PropertyValueFactory<>("done"));
        colDone.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else {
                    CheckBox cb = new CheckBox();
                    cb.getStyleClass().add("chore-checkbox");
                    ChoreData rowData = getTableView().getItems().get(getIndex());
                    cb.setSelected(rowData.getStatus().equals("Hoàn thành"));
                    cb.setOnAction(e -> {
                        String newStatus = cb.isSelected() ? "Hoàn thành" : "Chưa làm";
                        choreService.updateTaskStatus((int) rowData.getId(), newStatus);
                        loadDataFromDB();
                        table.refresh();
                    });
                    setGraphic(cb);
                    setAlignment(Pos.CENTER);
                }
            }
        });

        TableColumn<ChoreData, String> colCreated = new TableColumn<>(LanguageManager.get("assigned.time"));
        colCreated.getStyleClass().add("chore-col-center");
        colCreated.setCellValueFactory(new PropertyValueFactory<>("created"));

        TableColumn<ChoreData, String> colName = new TableColumn<>(LanguageManager.get("task.name"));
        colName.getStyleClass().add("chore-col-name");
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<ChoreData, String> colType = new TableColumn<>(LanguageManager.get("category"));
        colType.getStyleClass().add("chore-col-center");
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colType.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else {
                    String s = item;
                    if (s.equals("Vệ sinh")) s = LanguageManager.get("cleaning");
                    else if (s.equals("Quan hệ")) s = LanguageManager.get("relation");
                    else if (s.equals("Sắm sửa")) s = LanguageManager.get("shopping.chore");
                    else if (s.equals("Sửa chữa")) s = LanguageManager.get("maintenance");
                    else if (s.equals("Nấu nướng")) s = LanguageManager.get("cooking");
                    else if (s.equals("Khác")) s = LanguageManager.get("other");
                    setText(s);
                    setAlignment(Pos.CENTER);
                }
            }
        });

        TableColumn<ChoreData, String> colLoc = new TableColumn<>(LanguageManager.get("location"));
        colLoc.getStyleClass().add("chore-col-center");
        colLoc.setCellValueFactory(new PropertyValueFactory<>("loc"));

        TableColumn<ChoreData, String> colSender = new TableColumn<>(LanguageManager.get("assigned.by"));
        colSender.getStyleClass().add("chore-col-center");
        colSender.setCellValueFactory(new PropertyValueFactory<>("sender"));

        TableColumn<ChoreData, String> colStatus = new TableColumn<>(LanguageManager.get("status"));
        colStatus.getStyleClass().add("chore-col-center");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    String s = item;
                    if (s.equals("Chưa làm")) s = LanguageManager.get("pending");
                    else if (s.equals("Hoàn thành")) s = LanguageManager.get("done");
                    Label lbl = new Label(s);
                    lbl.getStyleClass().add("chore-status-tag");
                    if (item.equals("Hoàn thành")) lbl.getStyleClass().add("status-done");
                    else lbl.getStyleClass().add("status-pending");
                    setGraphic(lbl);
                    setAlignment(Pos.CENTER);
                }
            }
        });

        TableColumn<ChoreData, Void> colActions = new TableColumn<>(LanguageManager.get("action"));
        colActions.getStyleClass().add("chore-col-center");
        colActions.setCellFactory(tc -> new TableCell<>() {
            private final Button btnNote = new Button("📝");
            {
                btnNote.getStyleClass().add("chore-btn-action-note");
                btnNote.setOnAction(e -> showDetailModal(getTableView().getItems().get(getIndex())));
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else {
                    HBox box = new HBox(btnNote);
                    box.setAlignment(Pos.CENTER);
                    setGraphic(box);
                }
            }
        });

        table.getColumns().addAll(colDone, colCreated, colName, colType, colLoc, colSender, colStatus, colActions);
    }

    private void showDetailModal(ChoreData data) {
        VBox card = new VBox(20);
        card.getStyleClass().add("chore-modal-card");
        card.setAlignment(Pos.CENTER);
        card.setMaxSize(450, 500);
        card.setPadding(new Insets(35));

        StackPane headerIcon = new StackPane(new Label("📝"));
        headerIcon.getStyleClass().add("chore-modal-icon-wrap");

        Label title = new Label(data.getName());
        title.getStyleClass().add("chore-modal-title");
        title.setWrapText(true);
        title.setAlignment(Pos.CENTER);

        Label subTitle = new Label("$Ghi chú");
        subTitle.getStyleClass().add("chore-modal-subtitle-label");

        TextArea noteArea = new TextArea(data.getDesc());
        noteArea.getStyleClass().add("chore-modal-textarea");
        noteArea.setWrapText(true);
        noteArea.setPrefHeight(150);

        HBox btns = new HBox(15);
        btns.setAlignment(Pos.CENTER);

        Button btnSave = new Button(LanguageManager.get("save.note"));
        btnSave.getStyleClass().add("chore-btn-modal-save");
        btnSave.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(btnSave, Priority.ALWAYS);
        btnSave.setOnAction(e -> {
            models.Chores c = choreService.getChoreById((int) data.getId());
            if (c != null) {
                String baseName = c.getChoreName();
                if (baseName.contains("|||")) baseName = baseName.split("\\|\\|\\|")[0];
                c.setChoreName(baseName + "|||" + noteArea.getText().trim());
                choreService.updateTask(c);
            }
            loadDataFromDB();
            hideModal();
        });

        Button btnClose = new Button(LanguageManager.get("cancel"));
        btnClose.getStyleClass().add("chore-btn-modal-cancel");
        btnClose.setOnAction(e -> hideModal());

        btns.getChildren().addAll(btnSave, btnClose);

        card.getChildren().addAll(headerIcon, title, subTitle, noteArea, btns);
        displayModal(card);
    }

    private void applyFilters() {
        String search = searchField.getText().toLowerCase();
        String type = typeFilter.getValue();
        String status = statusFilter.getValue();

        filteredData.setPredicate(chore -> {
            boolean matchesSearch = chore.getName().toLowerCase().contains(search) || chore.getSender().toLowerCase().contains(search);
            boolean matchesType = type.equals("Tất cả loại") || chore.getType().equals(type);
            boolean matchesStatus = status.equals("Tất cả trạng thái") || chore.getStatus().equals(status);
            return matchesSearch && matchesType && matchesStatus;
        });
    }

    private void applySort() {
        String sort = sortCombo.getValue();
        if (sort == null) return;

        Comparator<ChoreData> comp;
        switch (sort) {
            case "Cũ nhất": comp = Comparator.comparing(ChoreData::getCreated); break;
            case "Tên (A-Z)": comp = Comparator.comparing(ChoreData::getName); break;
            case "Hạn chót": comp = Comparator.comparing(ChoreData::getDeadline); break;
            default: comp = (a, b) -> b.getCreated().compareTo(a.getCreated());
        }

        SortedList<ChoreData> sorted = new SortedList<>(filteredData);
        sorted.setComparator(comp);
        table.setItems(sorted);
    }

    private void displayModal(Pane content) {
        modalOverlay.getChildren().clear();
        modalOverlay.getChildren().add(content);
        modalOverlay.setVisible(true);
        modalOverlay.setAlignment(Pos.CENTER);
    }

    private void hideModal() { modalOverlay.setVisible(false); }

    public static class ChoreData {
        private long id;
        private String created, name, type, loc, sender, receiver, deadline, status, desc;
        public ChoreData(long id, String c, String n, String t, String l, String s, String r, String d, String st, String ds) {
            this.id = id; this.created = c; this.name = n; this.type = t; this.loc = l; this.sender = s; this.receiver = r; this.deadline = d; this.status = st; this.desc = ds;
        }

        public boolean isDone() { return "Hoàn thành".equals(status); }
        public long getId() { return id; }
        public String getCreated() { return created; }
        public String getName() { return name; }
        public String getType() { return type; }
        public String getLoc() { return loc; }
        public String getSender() { return sender; }
        public String getReceiver() { return receiver; }
        public String getDeadline() { return deadline; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getDesc() { return desc; }
        public void setDesc(String desc) { this.desc = desc; }
    }
}