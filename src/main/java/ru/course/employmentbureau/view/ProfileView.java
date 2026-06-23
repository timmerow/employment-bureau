package ru.course.employmentbureau.view;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import ru.course.employmentbureau.controller.ProfileController;
import ru.course.employmentbureau.model.ActivityType;
import ru.course.employmentbureau.model.Applicant;
import ru.course.employmentbureau.model.Employer;
import ru.course.employmentbureau.model.Profession;
import ru.course.employmentbureau.model.User;
import ru.course.employmentbureau.service.ProfileResult;

import java.util.ArrayList;
import java.util.List;

public class ProfileView {
    private static final String ADMIN_ROLE = "Администратор";
    private static final String EMPLOYER_ROLE = "Работодатель";
    private static final String APPLICANT_ROLE = "Соискатель";

    private final ProfileController profileController;
    private final String roleName;
    private final Runnable accountChangedAction;

    public ProfileView(User currentUser, String roleName, Runnable accountChangedAction) {
        profileController = new ProfileController(currentUser);
        this.roleName = roleName;
        this.accountChangedAction = accountChangedAction;
    }

    public Node build() {
        User user = profileController.loadCurrentUser();
        Label messageLabel = new Label();

        VBox root = new VBox(12);
        root.setPadding(new Insets(20));
        root.getChildren().add(new Label("Профиль пользователя"));
        root.getChildren().add(buildAccountForm(user, messageLabel));

        if (APPLICANT_ROLE.equals(roleName)) {
            root.getChildren().add(buildApplicantForm(messageLabel));
        } else if (EMPLOYER_ROLE.equals(roleName)) {
            root.getChildren().add(buildEmployerForm(messageLabel));
        } else if (ADMIN_ROLE.equals(roleName)) {
            root.getChildren().add(new Label("Для администратора доступны только данные аккаунта."));
        }

        root.getChildren().add(messageLabel);

        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        return scrollPane;
    }

    private VBox buildAccountForm(User user, Label messageLabel) {
        TextField loginField = new TextField(user.getLogin());
        PasswordField passwordField = new PasswordField();
        PasswordField repeatPasswordField = new PasswordField();
        passwordField.setPromptText("Новый пароль");
        repeatPasswordField.setPromptText("Повтор нового пароля");

        Button saveButton = new Button("Сохранить данные аккаунта");
        saveButton.setOnAction(event -> {
            ProfileResult result = profileController.updateAccount(
                    loginField.getText(),
                    passwordField.getText(),
                    repeatPasswordField.getText()
            );
            messageLabel.setText(result.getMessage());

            if (result.isSuccess()) {
                passwordField.clear();
                repeatPasswordField.clear();
                accountChangedAction.run();
            }
        });

        return new VBox(8,
                new Label("Данные аккаунта"),
                fieldRow("Логин", loginField),
                fieldRow("Новый пароль", passwordField),
                fieldRow("Повтор нового пароля", repeatPasswordField),
                saveButton
        );
    }

    private VBox buildApplicantForm(Label messageLabel) {
        Applicant applicant = profileController.loadApplicantProfile();

        if (applicant == null) {
            return new VBox(new Label("Профиль соискателя не найден."));
        }

        TextField firstNameField = new TextField(applicant.getFirstName());
        TextField lastNameField = new TextField(applicant.getLastName());
        TextField patronymicField = new TextField(valueOrEmpty(applicant.getPatronymic()));
        TextField phoneField = new TextField(applicant.getPhone());
        TextField emailField = new TextField(applicant.getEmail());
        TextField qualificationField = new TextField(applicant.getQualification());
        TextArea resumeArea = new TextArea(valueOrEmpty(applicant.getResume()));
        resumeArea.setPrefRowCount(3);
        VBox professionBox = new VBox(4);
        List<CheckBox> professionCheckBoxes = new ArrayList<>();
        Label professionMessage = new Label();
        setupProfessionCheckBoxes(professionBox, professionCheckBoxes, professionMessage, applicant.getIdApplicant());

        Button saveButton = new Button("Сохранить профиль");
        saveButton.setOnAction(event -> {
            applicant.setFirstName(firstNameField.getText());
            applicant.setLastName(lastNameField.getText());
            applicant.setPatronymic(patronymicField.getText());
            applicant.setPhone(phoneField.getText());
            applicant.setEmail(emailField.getText());
            applicant.setQualification(qualificationField.getText());
            applicant.setResume(resumeArea.getText());

            ProfileResult result = profileController.updateApplicantProfile(
                    applicant, getSelectedProfessionIds(professionCheckBoxes)
            );
            messageLabel.setText(result.getMessage());
        });

        return new VBox(8,
                new Label("Профиль соискателя"),
                fieldRow("Имя", firstNameField),
                fieldRow("Фамилия", lastNameField),
                fieldRow("Отчество", patronymicField),
                fieldRow("Телефон", phoneField),
                fieldRow("Email", emailField),
                fieldRow("Квалификация", qualificationField),
                fieldRow("Резюме", resumeArea),
                new Label("Профессии"),
                professionMessage,
                professionBox,
                saveButton
        );
    }

    private VBox buildEmployerForm(Label messageLabel) {
        Employer employer = profileController.loadEmployerProfile();

        if (employer == null) {
            return new VBox(new Label("Данные организации не найдены."));
        }

        ComboBox<ActivityType> activityTypeComboBox = new ComboBox<>();
        setupActivityTypeComboBox(activityTypeComboBox, employer.getIdActivityType());
        TextField organizationNameField = new TextField(employer.getOrganizationName());
        TextField addressField = new TextField(employer.getAddress());
        TextField phoneField = new TextField(employer.getPhone());
        TextField contactPersonField = new TextField(employer.getContactPerson());

        Label activityTypeMessage = new Label();
        if (activityTypeComboBox.getItems().isEmpty()) {
            activityTypeMessage.setText("Сначала нужно добавить вид деятельности через БД или администратора.");
        }

        Button saveButton = new Button("Сохранить организацию");
        saveButton.setOnAction(event -> {
            ActivityType activityType = activityTypeComboBox.getValue();
            employer.setIdActivityType(activityType == null ? 0 : activityType.getIdActivityType());
            employer.setOrganizationName(organizationNameField.getText());
            employer.setAddress(addressField.getText());
            employer.setPhone(phoneField.getText());
            employer.setContactPerson(contactPersonField.getText());

            ProfileResult result = profileController.updateEmployerProfile(employer);
            messageLabel.setText(result.getMessage());
        });

        return new VBox(8,
                new Label("Организация работодателя"),
                fieldRow("Вид деятельности", activityTypeComboBox),
                activityTypeMessage,
                fieldRow("Название организации", organizationNameField),
                fieldRow("Адрес", addressField),
                fieldRow("Телефон", phoneField),
                fieldRow("Контактное лицо", contactPersonField),
                saveButton
        );
    }

    private void setupActivityTypeComboBox(ComboBox<ActivityType> comboBox, int idActivityType) {
        List<ActivityType> activityTypes = profileController.findAllActivityTypes();
        comboBox.setItems(FXCollections.observableArrayList(activityTypes));
        comboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(ActivityType activityType) {
                if (activityType == null) {
                    return "";
                }

                return activityType.getActivityName();
            }

            @Override
            public ActivityType fromString(String string) {
                return null;
            }
        });

        for (ActivityType activityType : activityTypes) {
            if (activityType.getIdActivityType() == idActivityType) {
                comboBox.setValue(activityType);
                return;
            }
        }

        if (!comboBox.getItems().isEmpty()) {
            comboBox.setValue(comboBox.getItems().get(0));
        }
    }

    private void setupProfessionCheckBoxes(VBox professionBox, List<CheckBox> checkBoxes, Label messageLabel,
                                           int idApplicant) {
        List<Profession> professions = profileController.findAllProfessions();
        List<Profession> selectedProfessions = profileController.findApplicantProfessions(idApplicant);

        if (professions.isEmpty()) {
            messageLabel.setText("Сначала добавьте профессии.");
            return;
        }

        messageLabel.setText("");
        for (Profession profession : professions) {
            CheckBox checkBox = new CheckBox(profession.getProfessionName());
            checkBox.setUserData(profession.getIdProfession());
            checkBox.setSelected(hasProfession(selectedProfessions, profession.getIdProfession()));
            checkBoxes.add(checkBox);
            professionBox.getChildren().add(checkBox);
        }
    }

    private boolean hasProfession(List<Profession> professions, int idProfession) {
        for (Profession profession : professions) {
            if (profession.getIdProfession() == idProfession) {
                return true;
            }
        }

        return false;
    }

    private List<Integer> getSelectedProfessionIds(List<CheckBox> checkBoxes) {
        List<Integer> professionIds = new ArrayList<>();

        for (CheckBox checkBox : checkBoxes) {
            if (checkBox.isSelected()) {
                professionIds.add((Integer) checkBox.getUserData());
            }
        }

        return professionIds;
    }

    private VBox fieldRow(String labelText, Node field) {
        return new VBox(3, new Label(labelText), field);
    }

    private String valueOrEmpty(String value) {
        if (value == null) {
            return "";
        }

        return value;
    }
}
