package views.member;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.util.StringConverter;
import javafx.scene.image.Image;
import javafx.scene.paint.ImagePattern;

import java.util.ArrayList;
import java.util.List;

import models.Users;
import models.Chores;
import models.Tags;
import services.UserService;
import services.LanguageManager;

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

        VBox mainContent = new VBox(25);
        mainContent.setPadding(new Insets(30));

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
        modalOverlay.getStyleClass().add("modal-overlay");
        modalOverlay.setVisible(false);

        this.getChildren().addAll(mainContent, modalOverlay);
        renderMembers();
    }

    private void fetchRealData() {
        if (currentUser != null) {
            members = userService.getFamilyMembers(currentUser.getHouseId());
            statusList = new ArrayList<>();
            statusList.add(createTag(17, "OH_NHA"));
            statusList.add(createTag(18, "DI_LAM"));
            statusList.add(createTag(19, "DI_HOC"));
            statusList.add(createTag(20, "DI_CHO"));
            statusList.add(createTag(21, "VANG_MAT"));
            statusList.add(createTag(22, "DANG_NGU"));
            statusList.add(createTag(28, "KHAC"));
        }
    }

    private Tags createTag(int id, String name) {
        Tags t = new Tags(); t.setTagId(id); t.setTagName(name); return t;
    }

    private HBox createTopBar() {
        HBox header = new HBox();
        header.getStyleClass().add("mem-header-card");
        header.setPadding(new Insets(25, 35, 25, 35));
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleArea = new VBox(5);
        Label title = new Label(LanguageManager.get("family.member"));
        title.getStyleClass().add("mem-header-title-special");

        Label subTitle = new Label(LanguageManager.get("view.status"));
        subTitle.getStyleClass().add("mem-header-subtitle-special");

        titleArea.getChildren().addAll(title, subTitle);
        header.getChildren().add(titleArea);
        return header;
    }

    private void renderMembers() {
        memberGrid.getChildren().clear();
        for (Users m : members) {
            memberGrid.getChildren().add(createMemberCard(m));
        }
    }

    private VBox createMemberCard(Users m) {
        VBox card = new VBox(15);
        card.getStyleClass().add("mem-card-others");
        card.setPadding(new Insets(25));
        card.setPrefWidth(280);
        card.setAlignment(Pos.TOP_CENTER);

        HBox actions = new HBox(10);
        actions.setAlignment(Pos.TOP_RIGHT);

        Button btnInfo = new Button("ℹ");
        btnInfo.getStyleClass().add("mem-btn-icon-others");
        btnInfo.setOnAction(e -> showInfoModal(m));

        actions.getChildren().add(btnInfo);
        if (m.getUserId() == currentUser.getUserId()) {
            Button btnEdit = new Button("✎");
            btnEdit.getStyleClass().add("mem-btn-icon-others");
            btnEdit.setOnAction(e -> showEditModal(m));
            actions.getChildren().add(btnEdit);
        }

        String roleStr = (m.getRoleId() == 1) ? LanguageManager.get("owner") : LanguageManager.get("member");
        Label roleTag = new Label(roleStr);
        roleTag.getStyleClass().add(m.getRoleId() == 1 ? "mem-tag-admin" : "mem-tag-user");

        StackPane avatarFrame = new StackPane();
        avatarFrame.getStyleClass().add("mem-avatar-frame");
        String avStr = m.getAvatar();
        if (avStr != null && avStr.startsWith("file:")) {
            try {
                Circle clip = new Circle(40);
                clip.setFill(new ImagePattern(new Image(avStr)));
                avatarFrame.getChildren().add(clip);
            } catch (Exception ex) {
                Text t = new Text("👨"); t.getStyleClass().add("mem-avatar-text");
                avatarFrame.getChildren().add(t);
            }
        } else {
            Text t = new Text(avStr != null && !avStr.isEmpty() ? avStr : "👨");
            t.getStyleClass().add("mem-avatar-text");
            avatarFrame.getChildren().add(t);
        }

        Label name = new Label(m.getFullName());
        name.getStyleClass().add("mem-card-name");
        Label user = new Label("@" + m.getUsername());
        user.getStyleClass().add("mem-card-username");

        VBox titleBox = new VBox(3);
        titleBox.getStyleClass().add("mem-info-box");
        titleBox.setAlignment(Pos.CENTER);
        Label lblRank = new Label(LanguageManager.get("title")); lblRank.getStyleClass().add("mem-info-label");
        Label titleText = new Label(m.getTitle() != null ? m.getTitle() : LanguageManager.get("not.set"));
        titleText.setStyle("-fx-text-fill: #0924cf; -fx-font-weight: bold;");
        titleBox.getChildren().addAll(lblRank, titleText);

        ComboBox<Tags> statusCombo = new ComboBox<>();
        statusCombo.getStyleClass().add("mem-combo-others");
        statusCombo.getItems().addAll(statusList);
        statusCombo.setMaxWidth(Double.MAX_VALUE);
        statusCombo.setConverter(new StringConverter<Tags>() {
            @Override
            public String toString(Tags t) {
                if (t == null) return "";
                String key = t.getTagName();
                if (key.equals("OH_NHA")) return LanguageManager.get("at.home");
                if (key.equals("DI_LAM")) return LanguageManager.get("at.work");
                if (key.equals("DI_HOC")) return LanguageManager.get("at.school");
                if (key.equals("DI_CHO")) return LanguageManager.get("shopping");
                if (key.equals("VANG_MAT")) return LanguageManager.get("out");
                if (key.equals("DANG_NGU")) return LanguageManager.get("sleeping");
                if (key.equals("KHAC")) return LanguageManager.get("other");
                return key;
            }
            @Override public Tags fromString(String s) { return null; }
        });

        Tags currentTag = statusList.stream().filter(t -> t.getTagId() == m.getTagId()).findFirst().orElse(statusList.get(0));
        statusCombo.setValue(currentTag);

        if (m.getUserId() != currentUser.getUserId()) {
            statusCombo.setDisable(true);
            statusCombo.setOpacity(0.8);
        } else {
            statusCombo.setOnAction(e -> {
                Tags selected = statusCombo.getValue();
                if (selected != null) userService.updateCurrentStatus(m.getUserId(), selected.getTagId());
            });
        }

        Button btnTasks = new Button(LanguageManager.get("view.task"));
        btnTasks.getStyleClass().add("mem-btn-tasks-others");
        btnTasks.setMaxWidth(Double.MAX_VALUE);
        btnTasks.setOnAction(e -> showTaskModal(m));

        card.getChildren().addAll(actions, roleTag, avatarFrame, name, user, titleBox, statusCombo, btnTasks);
        return card;
    }

    private void showTaskModal(Users m) {
        VBox card = new VBox(20);
        card.getStyleClass().add("mem-modal-card-small");
        card.setPadding(new Insets(30));
        card.setMaxSize(400, 500);

        Label title = new Label(LanguageManager.get("task.for") + m.getFullName());
        title.getStyleClass().add("mem-modal-title");

        VBox list = new VBox(10);
        list.getStyleClass().add("mem-modal-list");

        List<Chores> memberTasks = userService.getMemberTasks(m.getUserId());
        if (memberTasks.isEmpty()) {
            Label empty = new Label(LanguageManager.get("no.task"));
            empty.setStyle("-fx-text-fill: #94a3b8;");
            list.getChildren().add(empty);
        } else {
            for (Chores chore : memberTasks) {
                String taskName = chore.getChoreName().split("\\|\\|\\|")[0];
                Label item = new Label("• " + taskName);
                item.getStyleClass().add("mem-task-bullet-item");
                item.setMaxWidth(Double.MAX_VALUE);
                list.getChildren().add(item);
            }
        }

        ScrollPane sp = new ScrollPane(list);
        sp.getStyleClass().add("mem-modal-scroll");
        sp.setFitToWidth(true);
        VBox.setVgrow(sp, Priority.ALWAYS);

        Button btnClose = new Button(LanguageManager.get("close"));
        btnClose.getStyleClass().add("mem-btn-modal-cancel");
        btnClose.setMaxWidth(Double.MAX_VALUE);
        btnClose.setOnAction(e -> hideModal());

        card.getChildren().addAll(title, sp, btnClose);
        displayModal(card);
    }

    private void showInfoModal(Users m) {
        VBox card = new VBox(20);
        card.getStyleClass().add("mem-modal-card-small");
        card.setPadding(new Insets(35));
        card.setAlignment(Pos.CENTER);
        card.setMaxSize(400, 550);

        Label title = new Label(LanguageManager.get("member.info"));
        title.getStyleClass().add("mem-modal-title");

        Circle avCircle = new Circle(50);
        avCircle.getStyleClass().add("avatar-preview-circle");
        String avStr = m.getAvatar();
        if (avStr != null && avStr.startsWith("file:")) {
            avCircle.setFill(new ImagePattern(new Image(avStr)));
        } else {
            avCircle.setFill(Color.web("#1e293b"));
        }

        Label name = new Label(m.getFullName());
        name.getStyleClass().add("mem-card-name");
        Label user = new Label("@" + m.getUsername());
        user.getStyleClass().add("mem-card-username");

        VBox grid = new VBox(15);
        grid.setAlignment(Pos.CENTER);
        String roleStr = (m.getRoleId() == 1) ? LanguageManager.get("owner") : LanguageManager.get("member");
        grid.getChildren().addAll(
                createInfoRow(LanguageManager.get("role") + ":", roleStr),
                createInfoRow(LanguageManager.get("age") + ":", String.valueOf(m.getAge())),
                createInfoRow(LanguageManager.get("email") + ":", m.getEmail() != null ? m.getEmail() : "N/A")
        );

        Label bio = new Label(m.getCaption() != null ? m.getCaption() : LanguageManager.get("no.note"));
        bio.getStyleClass().add("mem-modal-text-wrap");
        bio.setWrapText(true);

        Button btnClose = new Button(LanguageManager.get("close"));
        btnClose.getStyleClass().add("mem-btn-modal-cancel");
        btnClose.setMaxWidth(Double.MAX_VALUE);
        btnClose.setOnAction(e -> hideModal());

        card.getChildren().addAll(title, avCircle, name, user, grid, bio, btnClose);
        displayModal(card);
    }

    private HBox createInfoRow(String label, String val) {
        HBox h = new HBox(10);
        h.setAlignment(Pos.CENTER);
        Label l = new Label(label + ":"); l.getStyleClass().add("mem-info-label");
        Label v = new Label(val); v.setStyle("-fx-text-fill: #1e293b; -fx-font-weight: 900;");
        h.getChildren().addAll(l, v);
        return h;
    }

    private void showEditModal(Users m) {
        VBox card = new VBox(15);
        card.getStyleClass().add("mem-modal-card-small");
        card.setPadding(new Insets(35));
        card.setMaxSize(420, 600);

        Label title = new Label(LanguageManager.get("edit.profile"));
        title.getStyleClass().add("mem-modal-title");

        TextField nameIn = new TextField(m.getFullName()); nameIn.getStyleClass().add("mem-modal-input");
        TextField titleIn = new TextField(m.getTitle()); titleIn.getStyleClass().add("mem-modal-input");
        TextField emailIn = new TextField(m.getEmail()); emailIn.getStyleClass().add("mem-modal-input");
        TextArea noteIn = new TextArea(m.getCaption()); noteIn.getStyleClass().add("mem-modal-input");
        noteIn.setPrefHeight(100); noteIn.setWrapText(true);

        Button btnSave = new Button(LanguageManager.get("confirm"));
        btnSave.getStyleClass().add("mem-btn-modal-action");
        btnSave.setMaxWidth(Double.MAX_VALUE);
        btnSave.setOnAction(e -> {
            m.setFullName(nameIn.getText()); m.setTitle(titleIn.getText());
            m.setEmail(emailIn.getText()); m.setCaption(noteIn.getText());
            if(userService.updateMemberProfile(m)) { fetchRealData(); renderMembers(); hideModal(); }
        });

        Button btnCancel = new Button(LanguageManager.get("cancel"));
        btnCancel.getStyleClass().add("mem-btn-modal-cancel");
        btnCancel.setMaxWidth(Double.MAX_VALUE);
        btnCancel.setOnAction(e -> hideModal());

        card.getChildren().addAll(title, new Label(LanguageManager.get("full.name")), nameIn, new Label(LanguageManager.get("title")), titleIn, new Label(LanguageManager.get("email")), emailIn, new Label(LanguageManager.get("note")), noteIn, btnSave, btnCancel);
        card.getChildren().forEach(n -> { if(n instanceof Label && n != title) n.getStyleClass().add("mem-info-label"); });
        displayModal(card);
    }

    private void displayModal(Pane content) {
        modalOverlay.getChildren().setAll(content);
        modalOverlay.setAlignment(Pos.CENTER);
        modalOverlay.setVisible(true);
    }

    private void hideModal() { modalOverlay.setVisible(false); }
}