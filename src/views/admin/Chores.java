package views.admin;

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
import java.util.stream.Collectors;

import models.Users;
import models.Tags;
import services.ChoreService;
import services.LanguageManager;
import services.UserService;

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

    public Chores(Users currentUser) {
        this.currentUser = currentUser;
        this.choreService = new ChoreService();
        this.userService = new UserService();

        this.getStyleClass().add("chore-root-container");

        loadDataFromDB();

        filteredData = new FilteredList<>(masterData, p -> p == null ? false : true);

        VBox mainLayout = new VBox();
        mainLayout.getStyleClass().add("chore-main-layout");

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
        List<Users> family = userService.getFamilyMembers(currentUser.getHouseId());
        List<Integer> familyIds = family.stream().map(Users::getUserId).collect(Collectors.toList());
        List<Tags> tags = choreService.getChoreCategories();

        for (models.Chores c : dbChores) {
            if (familyIds.contains(c.getReceiverId()) || c.getDeliverId() == currentUser.getUserId()) {

                String tagName = tags.stream()
                        .filter(t -> t.getTagId() == c.getTagId())
                        .map(Tags::getTagName)
                        .findFirst().orElse("Khác");

                String receiverName = family.stream()
                        .filter(u -> u.getUserId() == c.getReceiverId())
                        .map(Users::getFullName)
                        .findFirst().orElse("Unknown");

                String senderName = family.stream()
                        .filter(u -> u.getUserId() == c.getDeliverId())
                        .map(Users::getFullName)
                        .findFirst().orElse("Unknown");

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
        VBox container = new VBox(25);
        container.getStyleClass().add("chore-top-container");

        HBox topRow = new HBox();
        topRow.getStyleClass().add("chore-header-row");
        topRow.setAlignment(Pos.CENTER_LEFT);

        HBox titleBox = new HBox();
        titleBox.getStyleClass().add("chore-title-box");
        titleBox.setAlignment(Pos.CENTER_LEFT);
        VBox texts = new VBox(5);
        texts.getStyleClass().add("chore-title-texts");
        Label t1 = new Label(LanguageManager.get("task.management"));
        t1.getStyleClass().add("chore-header-title");
        Label t2 = new Label(LanguageManager.get("assign.chore"));
        t2.getStyleClass().add("chore-header-subtitle");
        texts.getChildren().addAll(t1, t2);
        titleBox.getChildren().addAll(texts);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnAdd = new Button(LanguageManager.get("new.task"));
        btnAdd.getStyleClass().add("chore-btn-add");
        btnAdd.setOnAction(e -> showAddModal());

        topRow.getChildren().addAll(titleBox, spacer, btnAdd);

        HBox filterRow = new HBox(15);
        filterRow.getStyleClass().add("chore-filter-row");
        filterRow.setAlignment(Pos.CENTER_LEFT);
        filterRow.setPadding(new Insets(10, 0, 0, 0));

        searchField = new TextField();
        searchField.getStyleClass().add("chore-search-field");
        searchField.setPromptText(LanguageManager.get("search.task"));
        searchField.setPrefWidth(250);
        HBox.setHgrow(searchField, Priority.ALWAYS);
        searchField.textProperty().addListener((obs, old, newVal) -> applyFilters());

        sortCombo = new ComboBox<>(FXCollections.observableArrayList("Mới nhất", "Cũ nhất", "Tên (A-Z)", "Hạn chót"));
        sortCombo.getStyleClass().add("chore-sort-combo");
        sortCombo.setPromptText(LanguageManager.get("sort"));
        sortCombo.setPrefWidth(130);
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
        typeFilter.getStyleClass().add("chore-type-filter");
        typeFilter.setValue("Tất cả loại");
        typeFilter.setPrefWidth(140);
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
        statusFilter.getStyleClass().add("chore-status-filter");
        statusFilter.setValue("Tất cả trạng thái");
        statusFilter.setPrefWidth(160);
        statusFilter.setConverter(new StringConverter<String>() {
            @Override
            public String toString(String s) {
                if (s == null) return "";
                if (s.equals("Tất cả trạng thái")) return LanguageManager.get("all.status");
                if (s.equals("Chưa làm")) return LanguageManager.get("pending");
                if (s.equals("Hoàn thành")) return LanguageManager.get("completed");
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

        table.getColumns().forEach(col -> col.setReorderable(false));

        TableColumn<ChoreData, Boolean> colDone = new TableColumn<>(LanguageManager.get("done"));
        colDone.getStyleClass().add("chore-col-done");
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
        colCreated.getStyleClass().add("chore-col-created");
        colCreated.setCellValueFactory(new PropertyValueFactory<>("created"));
        colCreated.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else { setText(item); setAlignment(Pos.CENTER); }
            }
        });

        TableColumn<ChoreData, String> colName = new TableColumn<>(LanguageManager.get("task.name"));
        colName.getStyleClass().add("chore-col-name");
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colName.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else { setText(item); setAlignment(Pos.CENTER); }
            }
        });

        TableColumn<ChoreData, String> colType = new TableColumn<>(LanguageManager.get("category"));
        colType.getStyleClass().add("chore-col-type");
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colType.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else {
                    String s = item;
                    if (s.equals("Vệ sinh")) s = LanguageManager.get("cleaning");
                    else if (s.equals("Quan hệ")) s = LanguageManager.get("relations");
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
        colLoc.getStyleClass().add("chore-col-loc");
        colLoc.setCellValueFactory(new PropertyValueFactory<>("loc"));
        colLoc.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else { setText(item); setAlignment(Pos.CENTER); }
            }
        });

        TableColumn<ChoreData, String> colReceiver = new TableColumn<>(LanguageManager.get("assignee"));
        colReceiver.getStyleClass().add("chore-col-receiver");
        colReceiver.setCellValueFactory(new PropertyValueFactory<>("receiver"));
        colReceiver.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else { setText(item); setAlignment(Pos.CENTER); }
            }
        });

        TableColumn<ChoreData, String> colStatus = new TableColumn<>(LanguageManager.get("status"));
        colStatus.getStyleClass().add("chore-col-status");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setGraphic(null);
                else {
                    String s = item;
                    if (s.equals("Chưa làm")) s = LanguageManager.get("pending");
                    else if (s.equals("Hoàn thành")) s = LanguageManager.get("done");
                    Label lbl = new Label(s);
                    lbl.getStyleClass().add("chore-status-label");
                    if (item.equals("Hoàn thành")) lbl.getStyleClass().add("chore-status-done");
                    else lbl.getStyleClass().add("chore-status-pending");
                    setGraphic(lbl);
                    setAlignment(Pos.CENTER);
                }
            }
        });

        TableColumn<ChoreData, Void> colActions = new TableColumn<>(LanguageManager.get("action"));
        colActions.getStyleClass().add("chore-col-actions");
        colActions.setCellFactory(tc -> new TableCell<>() {
            private final Button btnNote = new Button("📝");
            private final Button btnDel = new Button("🗑");
            {
                btnNote.getStyleClass().add("chore-btn-note");
                btnDel.getStyleClass().add("chore-btn-delete");
                btnNote.setOnAction(e -> showDetailModal(getTableView().getItems().get(getIndex())));
                btnDel.setOnAction(e -> {
                    ChoreData data = getTableView().getItems().get(getIndex());
                    choreService.deleteTask((int) data.getId());
                    loadDataFromDB();
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else {
                    HBox box = new HBox(10, btnNote, btnDel);
                    box.getStyleClass().add("chore-action-box");
                    box.setAlignment(Pos.CENTER);
                    setGraphic(box);
                }
            }
        });

        table.getColumns().addAll(colDone, colCreated, colName, colType, colLoc, colReceiver, colStatus, colActions);
    }

    private void showAddModal() {
        VBox card = new VBox(15);
        card.getStyleClass().add("chore-modal-card");
        card.setMaxSize(420, 600);
        card.setAlignment(Pos.CENTER);

        Label title = new Label(LanguageManager.get("new.task"));
        title.getStyleClass().add("chore-modal-title");

        TextField nameIn = new TextField();
        nameIn.getStyleClass().add("chore-modal-field");
        nameIn.setPromptText(LanguageManager.get("task.name"));
        nameIn.setMaxWidth(Double.MAX_VALUE);

        TextField locIn = new TextField();
        locIn.getStyleClass().add("chore-modal-field");
        locIn.setPromptText(LanguageManager.get("location"));
        locIn.setMaxWidth(Double.MAX_VALUE);

        List<Tags> allTags = choreService.getChoreCategories();
        List<Tags> choreTags = allTags.stream()
                .filter(t -> (t.getTagId() >= 1 && t.getTagId() <= 5) || t.getTagId() == 28)
                .collect(java.util.stream.Collectors.toList());

        ComboBox<Tags> typeIn = new ComboBox<>(FXCollections.observableArrayList(choreTags));
        typeIn.getStyleClass().add("chore-modal-combo-gradient");
        typeIn.setPromptText(LanguageManager.get("category"));
        typeIn.setConverter(new StringConverter<Tags>() {
            @Override
            public String toString(Tags t) {
                if (t == null) return "";
                String s = t.getTagName();
                if (s.equals("Vệ sinh")) return LanguageManager.get("cleaning");
                if (s.equals("Quan hệ")) return LanguageManager.get("relation");
                if (s.equals("Sắm sửa")) return LanguageManager.get("shopping.chore");
                if (s.equals("Sửa chữa")) return LanguageManager.get("maintenance");
                if (s.equals("Nấu nướng")) return LanguageManager.get("cooking");
                if (s.equals("Khác")) return LanguageManager.get("other");
                return s;
            }
            @Override public Tags fromString(String s) { return null; }
        });
        typeIn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(typeIn, Priority.ALWAYS);

        ComboBox<Users> receiverIn = new ComboBox<>(FXCollections.observableArrayList(userService.getFamilyMembers(currentUser.getHouseId())));
        receiverIn.getStyleClass().add("chore-modal-combo-gradient");
        receiverIn.setPromptText(LanguageManager.get("assignee"));
        receiverIn.setConverter(new StringConverter<Users>() {
            @Override public String toString(Users u) { return u == null ? "" : u.getFullName(); }
            @Override public Users fromString(String s) { return null; }
        });
        receiverIn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(receiverIn, Priority.ALWAYS);

        HBox comboRow = new HBox(10, typeIn, receiverIn);
        comboRow.setAlignment(Pos.CENTER);

        TextArea descIn = new TextArea();
        descIn.getStyleClass().add("chore-modal-textarea");
        descIn.setPromptText(LanguageManager.get("details"));
        descIn.setPrefHeight(80);
        descIn.setWrapText(true);
        descIn.setMaxWidth(Double.MAX_VALUE);

        Button btnConfirm = new Button(LanguageManager.get("confirm"));
        btnConfirm.getStyleClass().add("chore-btn-confirm");
        btnConfirm.setMaxWidth(Double.MAX_VALUE);
        btnConfirm.setOnAction(e -> {
            if (nameIn.getText().isEmpty() || typeIn.getValue() == null || receiverIn.getValue() == null) return;
            models.Chores newChore = new models.Chores();
            newChore.setDeliverId(currentUser.getUserId());
            newChore.setReceiverId(receiverIn.getValue().getUserId());
            newChore.setTagId(typeIn.getValue().getTagId());
            newChore.setLocation(locIn.getText().trim());
            String combinedName = nameIn.getText().trim() + (descIn.getText().isEmpty() ? "" : "|||" + descIn.getText().trim());
            newChore.setChoreName(combinedName);
            choreService.assignTask(newChore);
            loadDataFromDB();
            hideModal();
        });

        Button btnCancel = new Button(LanguageManager.get("cancel"));
        btnCancel.getStyleClass().add("chore-btn-cancel");
        btnCancel.setMaxWidth(Double.MAX_VALUE);
        btnCancel.setOnAction(e -> hideModal());

        Label l1 = new Label(LanguageManager.get("task.name")); l1.getStyleClass().add("chore-modal-label");
        Label l2 = new Label(LanguageManager.get("location")); l2.getStyleClass().add("chore-modal-label");
        Label l3 = new Label(LanguageManager.get("category.and.assignee")); l3.getStyleClass().add("chore-modal-label");
        Label l4 = new Label(LanguageManager.get("note")); l4.getStyleClass().add("chore-modal-label");

        VBox.setMargin(l1, new Insets(0, 0, 0, 2));
        VBox.setMargin(l2, new Insets(0, 0, 0, 2));
        VBox.setMargin(l3, new Insets(0, 0, 0, 2));
        VBox.setMargin(l4, new Insets(0, 0, 0, 2));

        card.getChildren().addAll(title, l1, nameIn, l2, locIn, l3, comboRow, l4, descIn, btnConfirm, btnCancel);
        displayModal(card);
    }

    private void showDetailModal(ChoreData data) {
        VBox card = new VBox(15);
        card.getStyleClass().add("chore-modal-card");
        card.setMaxSize(380, 450);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(30));

        Label title = new Label(data.getName());
        title.getStyleClass().add("chore-modal-title");
        title.setWrapText(true);
        title.setAlignment(Pos.CENTER);

        Label subLabel = new Label(LanguageManager.get("note"));
        subLabel.getStyleClass().add("chore-modal-label");

        TextArea noteArea = new TextArea(data.getDesc());
        noteArea.getStyleClass().add("chore-modal-textarea");
        noteArea.setPrefHeight(120);
        noteArea.setWrapText(true);
        noteArea.setMaxWidth(Double.MAX_VALUE);

        Button btnSave = new Button(LanguageManager.get("save.note"));
        btnSave.getStyleClass().add("chore-btn-confirm");
        btnSave.setMaxWidth(Double.MAX_VALUE);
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
        btnClose.getStyleClass().add("chore-btn-cancel");
        btnClose.setMaxWidth(Double.MAX_VALUE);
        btnClose.setOnAction(e -> hideModal());

        card.getChildren().addAll(title, subLabel, noteArea, btnSave, btnClose);
        displayModal(card);
    }

    private void applyFilters() {
        String search = searchField.getText().toLowerCase();
        String type = typeFilter.getValue();
        String status = statusFilter.getValue();

        filteredData.setPredicate(chore -> {
            boolean matchesSearch = chore.getName().toLowerCase().contains(search) || chore.getReceiver().toLowerCase().contains(search);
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