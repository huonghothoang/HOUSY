package views;

import dao.HouseDAO;
import dao.UsersDAO;
import models.Houses;
import models.Users;
import services.LanguageManager;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import javafx.scene.paint.ImagePattern;
import javafx.util.StringConverter;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class Settings extends StackPane {

    private VBox root;
    private StackPane modalOverlay;

    private Label houseNameDisplay, inviteCodeDisplay, houseOwnerDisplay, memberCountDisplay;
    private Label displayFullName, displayUsername, displayRole, avatarPreview;
    private TextField editFullName, editUsername, editAge, editEmail, editPhone;
    private PasswordField editPassword, editConfirmPassword;
    private TextArea editCaption;

    private Users currentUser;
    private Houses currentHouse;
    private List<Users> familyMembers = new ArrayList<>();

    private UsersDAO usersDAO = new UsersDAO();
    private HouseDAO houseDAO = new HouseDAO();
    private String tempAvatarUri = null;

    public Settings(Users user) {
        this.currentUser = user;

        fetchRealData();

        try {
            this.getStylesheets().add(getClass().getResource("/views/settings.css").toExternalForm());
        } catch (Exception e) {
            System.err.println("Không tìm thấy file settings.css tại /views/settings.css");
        }

        if (currentUser.getRoleId() == 1) {
            this.getStyleClass().add("settings-admin-root");
        } else {
            this.getStyleClass().add("settings-member-root");
        }

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("settings-scroll");

        root = new VBox(30);
        root.setPadding(new Insets(30));
        root.getStyleClass().add("settings-main-layout");

        root.getChildren().add(createHouseInfoCard());
        root.getChildren().add(createProfileCard());
        root.getChildren().add(createBottomGrid());

        scrollPane.setContent(root);

        modalOverlay = new StackPane();
        modalOverlay.getStyleClass().add("modal-overlay");
        modalOverlay.setVisible(false);

        this.getChildren().addAll(scrollPane, modalOverlay);

        loadUserData();
    }

    private void fetchRealData() {
        if (currentUser != null) {
            currentHouse = houseDAO.selectById(currentUser.getHouseId());
            List<Users> allMembers = usersDAO.selectByHouseId(currentUser.getHouseId());
            familyMembers.clear();
            for (Users u : allMembers) {
                if (u.getUserId() != currentUser.getUserId()) {
                    familyMembers.add(u);
                }
            }
        }
    }

    private VBox createHouseInfoCard() {
        VBox card = new VBox(20);
        card.getStyleClass().add("house-info-card");
        card.setAlignment(Pos.CENTER);

        Label title = new Label(LanguageManager.get("house.information"));
        title.getStyleClass().add("settings-section-title");

        GridPane grid = new GridPane();
        grid.setHgap(50); grid.setVgap(15);
        grid.setAlignment(Pos.CENTER);

        VBox box1 = new VBox(5, new Label(LanguageManager.get("house.name")), houseNameDisplay = new Label());
        houseNameDisplay.setId("house-name-val");
        box1.setAlignment(Pos.CENTER);

        VBox box2 = new VBox(5, new Label(LanguageManager.get("invite.code")), new HBox(10, inviteCodeDisplay = new Label(), new Label("📋")));
        inviteCodeDisplay.setId("house-code-val");
        box2.setAlignment(Pos.CENTER);
        ((HBox)box2.getChildren().get(1)).setAlignment(Pos.CENTER);

        VBox box3 = new VBox(5, new Label(LanguageManager.get("owner")), houseOwnerDisplay = new Label());
        houseOwnerDisplay.setId("house-owner-val");
        box3.setAlignment(Pos.CENTER);

        VBox box4 = new VBox(5, new Label(LanguageManager.get("member")), memberCountDisplay = new Label());
        memberCountDisplay.setId("house-member-val");
        box4.setAlignment(Pos.CENTER);

        grid.add(box1, 0, 0); grid.add(box2, 1, 0); grid.add(box3, 2, 0); grid.add(box4, 3, 0);

        card.getChildren().addAll(title, grid);
        return card;
    }

    private VBox createProfileCard() {
        VBox section = new VBox(25);
        section.getStyleClass().add("profile-section-container");
        section.setAlignment(Pos.TOP_CENTER);

        Label title = new Label(LanguageManager.get("user.profile"));
        title.getStyleClass().add("settings-section-title");

        HBox mainBody = new HBox(40);
        mainBody.setAlignment(Pos.TOP_CENTER);

        VBox avatarCol = new VBox(15);
        avatarCol.getStyleClass().add("avatar-highlight-col");
        avatarCol.setPrefWidth(350);
        avatarCol.setAlignment(Pos.CENTER);

        StackPane avStack = new StackPane();
        avatarPreview = new Label();
        avatarPreview.getStyleClass().add("avatar-preview-circle");
        Button btnCam = new Button("📷");
        btnCam.getStyleClass().add("btn-change-avatar");
        btnCam.setOnAction(e -> handleAvatarSelection());

        avStack.getChildren().addAll(avatarPreview, btnCam);
        StackPane.setAlignment(btnCam, Pos.BOTTOM_RIGHT);
        avStack.setMaxWidth(Region.USE_PREF_SIZE);

        VBox nameInfo = new VBox(8);
        nameInfo.setAlignment(Pos.CENTER);
        displayRole = new Label();
        displayRole.getStyleClass().add("display-role-tag");

        displayFullName = new Label();
        displayFullName.getStyleClass().add("display-fullname-big");
        displayFullName.setWrapText(true);
        displayFullName.setMaxWidth(300);
        displayFullName.setAlignment(Pos.CENTER);

        displayUsername = new Label();
        displayUsername.getStyleClass().add("display-username-sub");
        nameInfo.getChildren().addAll(displayRole, displayFullName, displayUsername);

        avatarCol.getChildren().addAll(avStack, nameInfo);

        VBox formCol = new VBox(20);
        HBox.setHgrow(formCol, Priority.ALWAYS);
        formCol.getStyleClass().add("form-edit-col");

        GridPane formGrid = new GridPane();
        formGrid.setHgap(20);
        formGrid.setVgap(15);
        formGrid.setAlignment(Pos.CENTER);

        editFullName = new TextField();
        editFullName.getStyleClass().add("settings-field");

        editUsername = new TextField();
        editUsername.getStyleClass().add("settings-field");
        editUsername.setDisable(true);

        editAge = new TextField();
        editAge.getStyleClass().add("settings-field");

        editEmail = new TextField();
        editEmail.getStyleClass().add("settings-field");

        editPhone = new TextField();
        editPhone.getStyleClass().add("settings-field");

        formGrid.add(new Label(LanguageManager.get("full.name")), 0, 0); formGrid.add(editFullName, 0, 1);
        formGrid.add(new Label(LanguageManager.get("username")), 1, 0); formGrid.add(editUsername, 1, 1);
        formGrid.add(new Label(LanguageManager.get("age")), 0, 2); formGrid.add(editAge, 0, 3);
        formGrid.add(new Label(LanguageManager.get("phone.number")), 1, 2); formGrid.add(editPhone, 1, 3);
        formGrid.add(new Label(LanguageManager.get("email")), 0, 4, 2, 1); formGrid.add(editEmail, 0, 5, 2, 1);

        VBox passArea = new VBox(10);
        passArea.setAlignment(Pos.CENTER_LEFT);
        HBox passInputs = new HBox(15);
        editPassword = new PasswordField();
        editPassword.getStyleClass().add("settings-field");
        editPassword.setPromptText(LanguageManager.get("new.password"));

        editConfirmPassword = new PasswordField();
        editConfirmPassword.getStyleClass().add("settings-field");
        editConfirmPassword.setPromptText(LanguageManager.get("confirm.password"));

        HBox.setHgrow(editPassword, Priority.ALWAYS);
        HBox.setHgrow(editConfirmPassword, Priority.ALWAYS);
        passInputs.getChildren().addAll(editPassword, editConfirmPassword);
        passArea.getChildren().addAll(new Label(LanguageManager.get("change.password")), passInputs);

        formCol.getChildren().addAll(formGrid, passArea);

        mainBody.getChildren().addAll(avatarCol, formCol);

        VBox captionArea = new VBox(10);
        captionArea.setAlignment(Pos.CENTER);

        Label captionLabel = new Label(LanguageManager.get("note"));

        editCaption = new TextArea();
        editCaption.getStyleClass().add("settings-caption-area");
        editCaption.setPrefHeight(100);
        editCaption.setWrapText(true);
        editCaption.setMaxWidth(Double.MAX_VALUE);

        Button btnSave = new Button(LanguageManager.get("save"));
        btnSave.getStyleClass().add("btn-save-profile");
        btnSave.setMaxWidth(Double.MAX_VALUE);
        btnSave.setOnAction(e -> handleSave());

        captionArea.getChildren().addAll(captionLabel, editCaption, btnSave);

        section.getChildren().addAll(title, mainBody, captionArea);
        return section;
    }

    private GridPane createBottomGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(30);

        ColumnConstraints col1 = new ColumnConstraints(); col1.setPercentWidth(50);
        ColumnConstraints col2 = new ColumnConstraints(); col2.setPercentWidth(50);
        grid.getColumnConstraints().addAll(col1, col2);

        VBox guide = new VBox(10);
        guide.getStyleClass().add("guide-card");
        Label gTitle = new Label(LanguageManager.get("user.guide"));
        gTitle.getStyleClass().add("settings-section-title-small");

        Label gText = new Label(LanguageManager.get("guide.detail"));
        gText.setWrapText(true);
        guide.getChildren().addAll(gTitle, gText);

        VBox danger = new VBox(10);
        danger.getStyleClass().add("danger-card");
        Label dTitle = new Label(LanguageManager.get("danger.zone"));
        dTitle.getStyleClass().add("settings-section-title-red");

        Button btnDelete = new Button(LanguageManager.get("delete.account"));
        btnDelete.getStyleClass().add("btn-delete-account");
        btnDelete.setMaxWidth(Double.MAX_VALUE);
        btnDelete.setOnAction(e -> checkDeletePermission());

        Label dText = new Label(LanguageManager.get("delete.account.detail"));
        dText.setWrapText(true);
        danger.getChildren().addAll(dTitle, dText, btnDelete);

        grid.add(guide, 0, 0);
        grid.add(danger, 1, 0);
        return grid;
    }

    private void loadUserData() {
        houseNameDisplay.setText(currentHouse != null ? currentHouse.getHouseName() : LanguageManager.get("undefined"));
        inviteCodeDisplay.setText(currentHouse != null ? currentHouse.getInviteCode() : "N/A");
        memberCountDisplay.setText((familyMembers.size() + 1) + " " + LanguageManager.get("people"));

        String ownerStr = LanguageManager.get("unknown");
        if (currentUser.getRoleId() == 1) ownerStr = currentUser.getFullName();
        else {
            for (Users u : familyMembers) {
                if (u.getRoleId() == 1) { ownerStr = u.getFullName(); break; }
            }
        }
        houseOwnerDisplay.setText(ownerStr);

        displayFullName.setText(currentUser.getFullName());
        displayUsername.setText("@" + currentUser.getUsername());

        String roleStr = currentUser.getRoleId() == 1 ? LanguageManager.get("owner") : LanguageManager.get("member");
        displayRole.setText(roleStr);

        updateAvatarDisplay();

        editFullName.setText(currentUser.getFullName() != null ? currentUser.getFullName() : "");
        editUsername.setText(currentUser.getUsername());
        editAge.setText(currentUser.getAge() > 0 ? String.valueOf(currentUser.getAge()) : "");
        editEmail.setText(currentUser.getEmail() != null ? currentUser.getEmail() : "");
        editPhone.setText(currentUser.getPhone() != null ? currentUser.getPhone() : "");
        editCaption.setText(currentUser.getCaption() != null ? currentUser.getCaption() : "");
    }

    private void updateAvatarDisplay() {
        String userAvatar = currentUser.getAvatar();
        if (userAvatar != null && userAvatar.startsWith("file:")) {
            try {
                Image img = new Image(userAvatar, 150, 150, true, true);
                avatarPreview.setText("");
                avatarPreview.setGraphic(new Circle(75, new ImagePattern(img)));
            } catch (Exception e) {
                avatarPreview.setGraphic(null);
                avatarPreview.setText("👨");
            }
        } else {
            avatarPreview.setGraphic(null);
            avatarPreview.setText(userAvatar != null && !userAvatar.isEmpty() ? userAvatar : "👨");
        }
    }

    private void handleSave() {
        if (!editPassword.getText().isEmpty()) {
            if (!editPassword.getText().equals(editConfirmPassword.getText())) {
                showToast(LanguageManager.get("error"), LanguageManager.get("unmatch.password"));
                return;
            }
            currentUser.setPassword(editPassword.getText());
        }
        currentUser.setFullName(editFullName.getText());
        try {
            currentUser.setAge(editAge.getText().trim().isEmpty() ? 0 : Integer.parseInt(editAge.getText().trim()));
        } catch (Exception e) { return; }
        currentUser.setEmail(editEmail.getText());
        currentUser.setPhone(editPhone.getText());
        currentUser.setCaption(editCaption.getText());
        if (tempAvatarUri != null) currentUser.setAvatar(tempAvatarUri);

        if (usersDAO.update(currentUser)) {
            tempAvatarUri = null;
            loadUserData();
            editPassword.clear();
            editConfirmPassword.clear();
            showToast(LanguageManager.get("notification"), LanguageManager.get("change.saved"));
        }
    }

    private void handleAvatarSelection() {
        FileChooser fileChooser = new FileChooser();
        File selectedFile = fileChooser.showOpenDialog(null);
        if (selectedFile != null) {
            tempAvatarUri = selectedFile.toURI().toString();
            try {
                Image img = new Image(tempAvatarUri, 150, 150, true, true);
                avatarPreview.setText("");
                avatarPreview.setGraphic(new Circle(75, new ImagePattern(img)));
            } catch (Exception e) {}
        }
    }

    private void checkDeletePermission() {
        if (currentUser.getRoleId() == 1) {
            if (familyMembers.isEmpty()) { confirmDeleteAction(); return; }
            long otherAdminCount = familyMembers.stream().filter(u -> u.getRoleId() == 1).count();
            if (otherAdminCount >= 1) confirmDeleteAction();
            else showTransferModal();
        } else confirmDeleteAction();
    }

    private void showTransferModal() {
        VBox card = new VBox(20);
        card.getStyleClass().add("modal-card-custom");
        card.setAlignment(Pos.CENTER);
        card.setMaxSize(400, 300);

        Label title = new Label(LanguageManager.get("appoint.owner"));
        title.getStyleClass().add("settings-section-title");

        ComboBox<Users> nextOwnerCombo = new ComboBox<>(FXCollections.observableArrayList(familyMembers));
        nextOwnerCombo.getStyleClass().add("combo-box");
        nextOwnerCombo.setConverter(new StringConverter<Users>() {
            @Override public String toString(Users user) { return user != null ? user.getFullName() : ""; }
            @Override public Users fromString(String string) { return null; }
        });
        nextOwnerCombo.getSelectionModel().selectFirst();
        nextOwnerCombo.setMaxWidth(Double.MAX_VALUE);

        Button btnGo = new Button(LanguageManager.get("confirm"));
        btnGo.getStyleClass().add("btn-save-profile");
        btnGo.setMaxWidth(Double.MAX_VALUE);
        btnGo.setOnAction(e -> {
            Users selectedUser = nextOwnerCombo.getValue();
            if (selectedUser != null) {
                selectedUser.setRoleId(1);
                if(usersDAO.update(selectedUser)) { fetchRealData(); hideModal(); }
            }
        });

        Button btnCancel = new Button(LanguageManager.get("cancel"));
        btnCancel.getStyleClass().add("btn-modal-cancel-simple");
        btnCancel.setMaxWidth(Double.MAX_VALUE);
        btnCancel.setOnAction(e -> hideModal());

        card.getChildren().addAll(title, new Label(LanguageManager.get("choose.owner")), nextOwnerCombo, btnGo, btnCancel);
        displayModal(card);
    }

    private void confirmDeleteAction() {
        VBox card = new VBox(25);
        card.getStyleClass().add("modal-card-confirm-red");
        card.setAlignment(Pos.CENTER);
        card.setMaxSize(380, 250);

        Label title = new Label(LanguageManager.get("delete.account?"));
        title.getStyleClass().add("settings-section-title-red");

        Label msg = new Label(LanguageManager.get("confirm.delete"));
        msg.setWrapText(true);
        msg.getStyleClass().add("modal-text-white");

        HBox btnBox = new HBox(15);
        btnBox.setAlignment(Pos.CENTER);

        Button btnConfirm = new Button(LanguageManager.get("confirm"));
        btnConfirm.getStyleClass().add("btn-delete-account");

        Button btnCancel = new Button(LanguageManager.get("cancel"));
        btnCancel.getStyleClass().add("btn-modal-cancel-simple");

        btnConfirm.setOnAction(e -> {
            if (usersDAO.delete(currentUser.getUserId())) {
                try { hideModal(); new views.Login().start(new Stage()); ((Stage) this.getScene().getWindow()).close(); } catch (Exception ex) {}
            }
        });
        btnCancel.setOnAction(e -> hideModal());

        btnBox.getChildren().addAll(btnCancel, btnConfirm);
        card.getChildren().addAll(title, msg, btnBox);
        displayModal(card);
    }

    private void showToast(String title, String msg) {
        VBox toast = new VBox(10);
        toast.getStyleClass().add("modal-card-custom");
        toast.setAlignment(Pos.CENTER);
        toast.setMaxSize(300, 180);

        Label t = new Label(title);
        t.getStyleClass().add("settings-section-title-small");
        Label m = new Label(msg);
        m.getStyleClass().add("modal-text");

        Button b = new Button(LanguageManager.get("close"));
        b.getStyleClass().add("btn-modal-cancel-simple");
        b.setPrefWidth(120);
        b.setOnAction(e -> hideModal());

        toast.getChildren().addAll(t, m, b);
        displayModal(toast);
    }

    private void displayModal(Pane content) {
        modalOverlay.getChildren().clear();
        modalOverlay.getChildren().add(content);
        modalOverlay.setVisible(true);
    }

    private void hideModal() {
        modalOverlay.setVisible(false);
    }
}