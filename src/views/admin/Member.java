package views.admin;

import javafx.animation.*;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.util.Duration;
import javafx.util.StringConverter;
import javafx.scene.image.Image;
import javafx.scene.paint.ImagePattern;

import java.util.ArrayList;
import java.util.List;

import models.Users;
import models.Chores;
import models.Tags;
import services.LanguageManager;
import services.UserService;

public class Member extends StackPane {

    private FlowPane memberGrid;
    private List<Users> members = new ArrayList<>();
    private StackPane modalOverlay;

    private Users currentUser;
    private UserService userService;
    private List<Tags> statusList;

    public Member(Users currentUser) {
        this.currentUser = currentUser;
        this.userService = new UserService();

        this.getStyleClass().add("mem-root-pane");

        fetchRealData();

        VBox mainContent = new VBox();
        mainContent.setPadding(new Insets(10));
        mainContent.setSpacing(25);
        HBox header = createTopBar();

        memberGrid = new FlowPane();
        memberGrid.setHgap(25);
        memberGrid.setVgap(25);
        memberGrid.setAlignment(Pos.TOP_LEFT);

        ScrollPane scrollPane = new ScrollPane(memberGrid);
        scrollPane.getStyleClass().add("mem-scroll-pane");
        scrollPane.setFitToWidth(true);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        mainContent.getChildren().addAll(header, scrollPane);

        modalOverlay = new StackPane();
        modalOverlay.getStyleClass().add("mem-modal-overlay");
        modalOverlay.setVisible(false);

        this.getChildren().addAll(mainContent, modalOverlay);
        renderMembers();
    }

    private Tags createTag(int id, String name) {
        Tags t = new Tags();
        t.setTagId(id);
        t.setTagName(name);
        return t;
    }

    private void fetchRealData() {
        if (currentUser != null) {
            members = userService.getFamilyMembers(currentUser.getHouseId());
            statusList = new ArrayList<>();
            statusList.add(createTag(17, LanguageManager.get("at.home")));
            statusList.add(createTag(18, LanguageManager.get("at.work")));
            statusList.add(createTag(19, LanguageManager.get("at.school")));
            statusList.add(createTag(20, LanguageManager.get("shopping")));
            statusList.add(createTag(21, LanguageManager.get("out")));
            statusList.add(createTag(22, LanguageManager.get("sleeping")));
            statusList.add(createTag(28, LanguageManager.get("other")));
        }
    }

    private HBox createTopBar() {
        HBox header = new HBox();
        header.getStyleClass().add("mem-header-card");
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(25, 40, 25, 40));

        VBox titleArea = new VBox();
        titleArea.setSpacing(8);
        Label title = new Label(LanguageManager.get("member.management"));
        title.getStyleClass().add("mem-header-title-special");
        Label subTitle = new Label(LanguageManager.get("member.details"));
        subTitle.getStyleClass().add("mem-header-subtitle-special");
        titleArea.getChildren().addAll(title, subTitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnAdd = new Button(LanguageManager.get("add.member"));
        btnAdd.getStyleClass().add("mem-btn-add");
        btnAdd.setOnAction(e -> showAddMemberModal());

        header.getChildren().addAll(titleArea, spacer, btnAdd);
        return header;
    }

    private void renderMembers() {
        memberGrid.getChildren().clear();
        for (Users m : members) {
            memberGrid.getChildren().add(createMemberCard(m));
        }
    }

    private VBox createMemberCard(Users m) {
        VBox card = new VBox();
        card.setSpacing(15);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(25));
        card.setPrefWidth(300);
        card.getStyleClass().add("mem-card-others");

        AnchorPane actionLayer = new AnchorPane();
        HBox leftActions = new HBox(8);
        Button btnInfo = new Button("ℹ");
        btnInfo.getStyleClass().add("mem-btn-icon-others");
        btnInfo.setOnAction(e -> showInfoModal(m));

        Button btnEdit = new Button("✎");
        btnEdit.getStyleClass().add("mem-btn-icon-others");
        btnEdit.setOnAction(e -> showEditModal(m));

        leftActions.getChildren().addAll(btnInfo, btnEdit);
        actionLayer.getChildren().add(leftActions);
        AnchorPane.setLeftAnchor(leftActions, 0.0);

        if (m.getUserId() != currentUser.getUserId()) {
            Button btnDel = new Button("✕");
            btnDel.getStyleClass().add("mem-btn-icon-del");
            btnDel.setOnAction(e -> {
                String confirmMsg = LanguageManager.get("member.delete");

                showConfirmModal(LanguageManager.get("delete.account?"), confirmMsg, () -> {
                    boolean success = userService.removeMemberFromFamily(m.getUserId());
                    if (success) {
                        fetchRealData();
                        renderMembers();
                        showToast(LanguageManager.get("success"), LanguageManager.get("member.deleted"));
                    } else {
                        showToast(LanguageManager.get("error"), LanguageManager.get("action.failed"));
                    }
                });
            });
            actionLayer.getChildren().add(btnDel);
            AnchorPane.setRightAnchor(btnDel, 0.0);
        }

        String roleStr = (m.getRoleId() == 1) ? LanguageManager.get("owner") : LanguageManager.get("member");
        Label roleTag = new Label(roleStr);
        roleTag.getStyleClass().add(m.getRoleId() == 1 ? "mem-tag-admin" : "mem-tag-user");

        StackPane avatarFrame = new StackPane();
        avatarFrame.getStyleClass().add("mem-avatar-frame");
        String avStr = m.getAvatar();
        if (avStr != null && avStr.startsWith("file:")) {
            try {
                Circle clip = new Circle(45);
                clip.setFill(new ImagePattern(new Image(avStr)));
                avatarFrame.getChildren().add(clip);
            } catch (Exception ex) {
                avatarFrame.getChildren().add(new Text("👨"));
            }
        } else {
            Text avText = new Text(avStr != null && !avStr.isEmpty() ? avStr : "👨");
            avText.getStyleClass().add("mem-avatar-text");
            avatarFrame.getChildren().add(avText);
        }

        Label name = new Label(m.getFullName() != null ? m.getFullName() : "");
        name.getStyleClass().add("mem-card-name");
        Label user = new Label("@" + m.getUsername());
        user.getStyleClass().add("mem-card-username");

        VBox titleBox = new VBox(2);
        titleBox.getStyleClass().add("mem-info-box");
        titleBox.setAlignment(Pos.CENTER);
        Label titleText = new Label(m.getTitle() != null ? m.getTitle() : LanguageManager.get("not.set"));
        titleText.getStyleClass().add("mem-card-title-text");
        Label capLabel = new Label(LanguageManager.get("title"));
        capLabel.getStyleClass().add("mem-info-label");
        titleBox.getChildren().addAll(capLabel, titleText);

        ComboBox<Tags> statusCombo = new ComboBox<>();
        statusCombo.getStyleClass().add("mem-combo-others");
        statusCombo.setMaxWidth(Double.MAX_VALUE);
        statusCombo.getItems().addAll(statusList);
        statusCombo.setConverter(new StringConverter<Tags>() {
            @Override public String toString(Tags t) { return t != null ? t.getTagName() : ""; }
            @Override public Tags fromString(String s) { return null; }
        });

        Tags currentTag = statusList.stream().filter(t -> t.getTagId() == m.getTagId()).findFirst().orElse(null);
        if (currentTag == null && !statusList.isEmpty()) {
            currentTag = statusList.stream().filter(t -> t.getTagId() == 17).findFirst().orElse(statusList.get(0));
        }
        statusCombo.setValue(currentTag);

        if (m.getUserId() != currentUser.getUserId()) statusCombo.setDisable(true);
        else {
            statusCombo.setOnAction(e -> {
                Tags selected = statusCombo.getValue();
                if (selected != null) userService.updateCurrentStatus(m.getUserId(), selected.getTagId());
            });
        }

        Button btnTasks = new Button(LanguageManager.get("view.task"));
        btnTasks.getStyleClass().add("mem-btn-tasks-others");
        btnTasks.setOnAction(e -> showTaskModal(m));

        card.getChildren().addAll(actionLayer, roleTag, avatarFrame, name, user, titleBox, statusCombo, btnTasks);
        return card;
    }

    private void showTaskModal(Users m) {
        VBox card = new VBox(20);
        card.getStyleClass().add("mem-modal-card-small");
        card.setMaxSize(420, 480);
        card.setPadding(new Insets(30));

        String titleStr = m.getTitle() != null && !m.getTitle().isEmpty() ? m.getTitle() : m.getFullName();
        Label mHeaderLabel = new Label(LanguageManager.get("task.for") + titleStr);
        mHeaderLabel.getStyleClass().add("mem-modal-title");

        VBox list = new VBox(12);
        list.getStyleClass().add("mem-modal-list");
        List<Chores> memberTasks = userService.getMemberTasks(m.getUserId());
        if (memberTasks.isEmpty()) {
            Label empty = new Label(LanguageManager.get("no.task"));
            empty.getStyleClass().add("mem-modal-text-dim");
            list.getChildren().add(empty);
        } else {
            for (Chores chore : memberTasks) {
                String taskName = chore.getChoreName();
                if(taskName != null && taskName.contains("|||")) taskName = taskName.split("\\|\\|\\|")[0];
                Label item = new Label("• " + taskName);
                item.getStyleClass().add("mem-task-bullet-item");
                list.getChildren().add(item);
            }
        }

        ScrollPane scrollPane = new ScrollPane(list);
        scrollPane.getStyleClass().add("mem-modal-scroll");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        HBox footer = new HBox();
        footer.setAlignment(Pos.CENTER);
        Button btnClose = new Button(LanguageManager.get("close"));
        btnClose.getStyleClass().add("mem-btn-modal-action");
        btnClose.setOnAction(e -> hideModal());
        footer.getChildren().add(btnClose);

        card.getChildren().addAll(mHeaderLabel, scrollPane, footer);
        displayModal(card);
    }

    private void showInfoModal(Users m) {
        VBox content = new VBox(20);
        content.getStyleClass().add("mem-modal-card-small");
        content.setMaxSize(400, 520);
        content.setPadding(new Insets(30));
        content.setAlignment(Pos.CENTER);

        StackPane av = new StackPane();
        av.getStyleClass().add("mem-avatar-frame");
        String avStr = m.getAvatar();
        if (avStr != null && avStr.startsWith("file:")) {
            try {
                Circle clip = new Circle(45);
                clip.setFill(new ImagePattern(new Image(avStr)));
                av.getChildren().add(clip);
            } catch (Exception ex) {
                av.getChildren().add(new Text("👨"));
            }
        } else {
            Text avIcon = new Text(avStr != null && !avStr.isEmpty() ? avStr : "👨");
            avIcon.getStyleClass().add("mem-avatar-text");
            av.getChildren().add(avIcon);
        }

        Label name = new Label(m.getFullName());
        name.getStyleClass().add("mem-card-name");
        Label user = new Label("@" + m.getUsername());
        user.getStyleClass().add("mem-card-username");

        GridPane grid = new GridPane();
        grid.getStyleClass().add("mem-modal-grid");
        grid.setHgap(15); grid.setVgap(10);
        grid.setAlignment(Pos.CENTER);
        String roleStr = (m.getRoleId() == 1) ? LanguageManager.get("owner") : LanguageManager.get("member");
        grid.add(new Label(LanguageManager.get("role") + ":"), 0, 0); grid.add(new Label(roleStr), 1, 0);
        grid.add(new Label(LanguageManager.get("age") + ":"), 0, 1); grid.add(new Label(String.valueOf(m.getAge())), 1, 1);
        grid.add(new Label(LanguageManager.get("email") + ":"), 0, 2); grid.add(new Label(m.getEmail() != null ? m.getEmail() : "N/A"), 1, 2);

        Label note = new Label(m.getCaption() != null ? m.getCaption() : LanguageManager.get("no.note"));
        note.setWrapText(true);
        note.getStyleClass().add("mem-modal-text-italic");

        Button btnClose = new Button(LanguageManager.get("close"));
        btnClose.getStyleClass().add("mem-btn-modal-action");
        btnClose.setOnAction(e -> hideModal());

        content.getChildren().addAll(av, name, user, grid, note, btnClose);
        displayModal(content);
    }

    private void showEditModal(Users m) {
        VBox card = new VBox(15);
        card.getStyleClass().add("mem-modal-card-small");
        card.setMaxSize(420, 580);
        card.setPadding(new Insets(30));

        Label head = new Label(LanguageManager.get("edit.member"));
        head.getStyleClass().add("mem-modal-title");

        TextField nameIn = new TextField(m.getFullName());
        TextField titleIn = new TextField(m.getTitle());
        TextField emailIn = new TextField(m.getEmail() != null ? m.getEmail() : "");
        TextArea noteIn = new TextArea(m.getCaption() != null ? m.getCaption() : "");
        nameIn.getStyleClass().add("mem-modal-input");
        titleIn.getStyleClass().add("mem-modal-input");
        emailIn.getStyleClass().add("mem-modal-input");
        noteIn.getStyleClass().add("mem-modal-input");
        noteIn.setPrefHeight(80);

        ToggleGroup roleGroup = new ToggleGroup();
        RadioButton rbAdmin = new RadioButton(LanguageManager.get("owner")); rbAdmin.setToggleGroup(roleGroup);
        RadioButton rbMember = new RadioButton(LanguageManager.get("member")); rbMember.setToggleGroup(roleGroup);
        rbAdmin.getStyleClass().add("mem-modal-radio");
        rbMember.getStyleClass().add("mem-modal-radio");

        if (m.getRoleId() == 1) rbAdmin.setSelected(true);
        else rbMember.setSelected(true);

        HBox roleContainer = new HBox(20, rbAdmin, rbMember);
        roleContainer.setAlignment(Pos.CENTER_LEFT);

        Button btnSave = new Button(LanguageManager.get("confirm"));
        btnSave.getStyleClass().add("mem-btn-modal-action");
        btnSave.setMaxWidth(Double.MAX_VALUE);

        btnSave.setOnAction(e -> {
            int newRoleId = rbAdmin.isSelected() ? 1 : 2;

            if (m.getRoleId() == 1 && newRoleId == 2) {
                long adminCount = members.stream().filter(u -> u.getRoleId() == 1).count();
                if (adminCount <= 1) {
                    showToast(LanguageManager.get("warning"), LanguageManager.get("one.owner"));
                    return;
                }
            }

            m.setFullName(nameIn.getText());
            m.setTitle(titleIn.getText());
            m.setEmail(emailIn.getText());
            m.setCaption(noteIn.getText());
            m.setRoleId(newRoleId);

            if(userService.updateMemberProfile(m)) {
                fetchRealData();
                renderMembers();
                hideModal();
            }
        });

        Button btnCancel = new Button(LanguageManager.get("cancel"));
        btnCancel.getStyleClass().add("mem-btn-modal-cancel");
        btnCancel.setMaxWidth(Double.MAX_VALUE);
        btnCancel.setOnAction(e -> hideModal());

        card.getChildren().addAll(head, new Label(LanguageManager.get("full.name")), nameIn, new Label(LanguageManager.get("title")), titleIn, new Label(LanguageManager.get("role")), roleContainer, new Label(LanguageManager.get("email")), emailIn, new Label(LanguageManager.get("note")), noteIn, btnSave, btnCancel);
        card.getChildren().forEach(n -> { if(n instanceof Label && n != head) n.getStyleClass().add("mem-modal-label-small"); });
        displayModal(card);
    }

    private void showAddMemberModal() {
        VBox card = new VBox(15);
        card.getStyleClass().add("mem-modal-card-small");
        card.setMaxSize(420, 620);
        card.setPadding(new Insets(30));

        Label head = new Label(LanguageManager.get("add.member"));
        head.getStyleClass().add("mem-modal-title");

        TextField nameF = new TextField();
        TextField userF = new TextField();
        TextField titleF = new TextField();
        PasswordField passF = new PasswordField();
        nameF.getStyleClass().add("mem-modal-input");
        userF.getStyleClass().add("mem-modal-input");
        titleF.getStyleClass().add("mem-modal-input");
        passF.getStyleClass().add("mem-modal-input");

        ToggleGroup roleGroup = new ToggleGroup();
        RadioButton rbAdmin = new RadioButton(LanguageManager.get("owner")); rbAdmin.setToggleGroup(roleGroup);
        RadioButton rbMember = new RadioButton(LanguageManager.get("member")); rbMember.setToggleGroup(roleGroup);
        rbAdmin.getStyleClass().add("mem-modal-radio");
        rbMember.getStyleClass().add("mem-modal-radio");
        rbMember.setSelected(true);

        HBox roleContainer = new HBox(20, rbAdmin, rbMember);
        roleContainer.setAlignment(Pos.CENTER_LEFT);

        Button btnCreate = new Button(LanguageManager.get("confirm"));
        btnCreate.getStyleClass().add("mem-btn-modal-action");
        btnCreate.setMaxWidth(Double.MAX_VALUE);
        btnCreate.setOnAction(e -> {
            Users newUser = new Users();
            newUser.setFullName(nameF.getText().trim()); newUser.setUsername(userF.getText().trim()); newUser.setTitle(titleF.getText().trim());
            newUser.setPassword(passF.getText()); newUser.setRoleId(rbAdmin.isSelected() ? 1 : 2); newUser.setTagId(17); newUser.setAvatar("👤");
            if(userService.addMemberToFamily(newUser, currentUser.getHouseId())) { fetchRealData(); renderMembers(); hideModal(); }
        });

        Button btnCancel = new Button(LanguageManager.get("cancel"));
        btnCancel.getStyleClass().add("mem-btn-modal-cancel");
        btnCancel.setMaxWidth(Double.MAX_VALUE);
        btnCancel.setOnAction(e -> hideModal());

        card.getChildren().addAll(head, new Label(LanguageManager.get("full.name")), nameF, new Label(LanguageManager.get("username")), userF, new Label(LanguageManager.get("title")), titleF, new Label(LanguageManager.get("password")), passF, new Label(LanguageManager.get("role")), roleContainer, btnCreate, btnCancel);
        card.getChildren().forEach(n -> { if(n instanceof Label && n != head) n.getStyleClass().add("mem-modal-label-small"); });
        displayModal(card);
    }

    private void showConfirmModal(String title, String msg, Runnable onConfirm) {
        VBox toast = new VBox(20);
        toast.getStyleClass().add("mem-modal-confirm-card");
        toast.setMaxSize(360, 260);
        toast.setPadding(new Insets(30));
        toast.setAlignment(Pos.CENTER);

        Label t = new Label(title);
        t.getStyleClass().add("mem-modal-title-red");

        Label m = new Label(msg);
        m.getStyleClass().add("mem-modal-text-wrap");
        m.setWrapText(true);
        m.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        HBox btns = new HBox(15);
        btns.setAlignment(Pos.CENTER);

        Button c = new Button(LanguageManager.get("cancel"));
        c.getStyleClass().add("mem-btn-confirm-cancel");
        c.setOnAction(e -> hideModal());

        Button ok = new Button(LanguageManager.get("confirm"));
        ok.getStyleClass().add("mem-btn-confirm-del");
        ok.setOnAction(e -> {
            onConfirm.run();
        });

        btns.getChildren().addAll(c, ok);
        toast.getChildren().addAll(t, m, btns);
        displayModal(toast);
    }

    private void showToast(String title, String msg) {
        VBox toast = new VBox(15);
        toast.getStyleClass().add("mem-modal-card-small");
        toast.setMaxSize(320, 200);
        toast.setPadding(new Insets(25));
        toast.setAlignment(Pos.CENTER);

        Label t = new Label(title); t.getStyleClass().add("mem-modal-title");
        Label m = new Label(msg); m.getStyleClass().add("mem-modal-text-wrap");
        Button b = new Button(LanguageManager.get("close")); b.getStyleClass().add("mem-btn-modal-action");
        b.setOnAction(e -> hideModal());

        toast.getChildren().addAll(t, m, b);
        displayModal(toast);
    }

    private void displayModal(Pane content) {
        modalOverlay.getChildren().clear();
        modalOverlay.getChildren().add(content);
        modalOverlay.setVisible(true);
        FadeTransition ft = new FadeTransition(Duration.millis(250), modalOverlay);
        ft.setFromValue(0); ft.setToValue(1); ft.play();
    }

    private void hideModal() {
        FadeTransition ft = new FadeTransition(Duration.millis(200), modalOverlay);
        ft.setFromValue(1); ft.setToValue(0);
        ft.setOnFinished(e -> modalOverlay.setVisible(false));
        ft.play();
    }
}