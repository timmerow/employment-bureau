package ru.course.employmentbureau.view;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.Node;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ru.course.employmentbureau.controller.MainController;
import ru.course.employmentbureau.model.User;

import java.util.List;

public class MainView {
    private final MainController mainController;

    public MainView(User currentUser) {
        mainController = new MainController(currentUser);
    }

    public void show(Stage stage) {
        Label titleLabel = new Label("Бюро по трудоустройству");
        Label userLabel = new Label("Пользователь: " + mainController.getLogin());
        Label roleLabel = new Label("Роль: " + mainController.getRoleName());
        Button accountButton = new Button("Мой аккаунт");
        Button logoutButton = new Button("Выйти");

        HBox header = new HBox(20, titleLabel, userLabel, roleLabel, accountButton, logoutButton);
        header.setPadding(new Insets(12));

        Label contentLabel = new Label("Выберите раздел.");
        contentLabel.setPadding(new Insets(20));

        VBox menu = buildMenu(contentLabel);
        menu.setPadding(new Insets(12));

        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setLeft(menu);
        root.setCenter(contentLabel);

        accountButton.setOnAction(event -> root.setCenter(buildProfileView(userLabel)));

        logoutButton.setOnAction(event -> {
            mainController.logout();
            stage.close();
            Stage loginStage = new Stage();
            new LoginView().show(loginStage);
        });

        stage.setTitle("Главное окно");
        stage.setScene(new Scene(root, 800, 500));
        stage.show();
    }

    private VBox buildMenu(Label contentLabel) {
        VBox menu = new VBox(8);
        Label menuTitle = new Label("Разделы");
        menu.getChildren().add(menuTitle);

        List<String> sections = mainController.getAvailableSections();
        if (sections.isEmpty()) {
            menu.getChildren().add(new Label("Нет доступных разделов."));
            return menu;
        }

        for (String section : sections) {
            Button sectionButton = new Button(section);
            sectionButton.setMaxWidth(Double.MAX_VALUE);
            sectionButton.setOnAction(event -> {
                BorderPane root = (BorderPane) menu.getScene().getRoot();
                if (isProfileSection(section)) {
                    Label userLabel = (Label) ((HBox) root.getTop()).getChildren().get(1);
                    root.setCenter(buildProfileView(userLabel));
                } else if ("Пользователи".equals(section)) {
                    root.setCenter(new UserAdminView(mainController.getCurrentUser()).build());
                } else if ("Работодатели".equals(section)) {
                    root.setCenter(new EmployerAdminView(mainController.getCurrentUser()).build());
                } else if ("Соискатели".equals(section)) {
                    root.setCenter(new ApplicantAdminView(mainController.getCurrentUser()).build());
                } else if ("Профессии".equals(section)) {
                    root.setCenter(new ProfessionView(mainController.getCurrentUser()).build());
                } else if ("Виды деятельности".equals(section)) {
                    root.setCenter(new ActivityTypeView(mainController.getCurrentUser()).build());
                } else if ("Вакансии".equals(section) || "Мои вакансии".equals(section)
                        || "Открытые вакансии".equals(section)) {
                    root.setCenter(new VacancyView(mainController.getCurrentUser()).build());
                } else if ("Отклики".equals(section) || "Отклики на вакансии".equals(section)
                        || "Мои отклики".equals(section)) {
                    root.setCenter(new ApplicationView(mainController.getCurrentUser()).build());
                } else if ("Документы трудоустройства".equals(section) || "Документы".equals(section)
                        || "Мои документы".equals(section)) {
                    root.setCenter(new EmploymentDocumentView(mainController.getCurrentUser()).build());
                } else if ("Отчёты".equals(section) || "Сводка".equals(section)) {
                    root.setCenter(new ReportView(mainController.getCurrentUser()).build());
                } else {
                    contentLabel.setText(mainController.selectSection(section));
                    root.setCenter(contentLabel);
                }
            });
            menu.getChildren().add(sectionButton);
        }

        return menu;
    }

    private boolean isProfileSection(String section) {
        return "Мой профиль".equals(section) || "Моя организация".equals(section);
    }

    private Node buildProfileView(Label userLabel) {
        return new ProfileView(
                mainController.getCurrentUser(),
                mainController.getRoleName(),
                () -> userLabel.setText("Пользователь: " + mainController.getLogin())
        ).build();
    }
}
