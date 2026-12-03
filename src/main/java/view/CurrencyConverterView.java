package view;

import controller.ConverterException;
import controller.CurrencyController;
import datasource.MariaDbJpaConnection;
import entity.Currency;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * View: the user interface of the currency converter (same as in assignments 6.2 and 7.2).
 * The currencies now come from the database through the controller.
 */
public class CurrencyConverterView extends Application {
    private CurrencyController controller;

    private final TextField amountField = new TextField();
    private final TextField resultField = new TextField();
    private final ChoiceBox<Currency> fromBox = new ChoiceBox<>();
    private final ChoiceBox<Currency> toBox = new ChoiceBox<>();
    private final Button convertButton = new Button("Convert");
    private final Label messageLabel = new Label();

    @Override
    public void init() {
        controller = new CurrencyController();
    }

    @Override
    public void start(Stage stage) {
        // --- title and instructions ---
        Label title = new Label("Currency Converter");
        title.getStyleClass().add("title");
        Label instructions = new Label(
                "1. Type the amount you want to convert.\n" +
                "2. Choose the currency you have (From) and the currency you want (To).\n" +
                "3. Press Convert. The result appears in the Result field.");
        instructions.getStyleClass().add("instructions");
        VBox top = new VBox(5, title, instructions);

        // --- amount: only numbers with an optional decimal point can be typed (error prevention) ---
        amountField.setPromptText("e.g. 100");
        amountField.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().matches("\\d*(\\.\\d{0,2})?") ? change : null));

        resultField.setEditable(false);
        resultField.setFocusTraversable(false);
        fromBox.setMaxWidth(Double.MAX_VALUE);
        toBox.setMaxWidth(Double.MAX_VALUE);

        // labels directly on top of the choice boxes
        VBox fromGroup = new VBox(5, new Label("From currency:"), fromBox);
        VBox toGroup = new VBox(5, new Label("To currency:"), toBox);
        HBox currencies = new HBox(15, fromGroup, toGroup);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(12);
        form.add(new Label("Amount:"), 0, 0);
        form.add(amountField, 1, 0);
        form.add(currencies, 0, 1, 2, 1);
        form.add(convertButton, 1, 2);
        form.add(new Label("Result:"), 0, 3);
        form.add(resultField, 1, 3);

        messageLabel.getStyleClass().add("message");
        messageLabel.setWrapText(true);

        BorderPane root = new BorderPane();
        root.setTop(top);
        root.setCenter(form);
        root.setBottom(messageLabel);
        root.setPadding(new Insets(20));
        BorderPane.setMargin(form, new Insets(15, 0, 15, 0));

        convertButton.setOnAction(e -> convert());
        amountField.setOnAction(e -> convert()); // Enter key also converts

        loadCurrencies();

        Scene scene = new Scene(root, 520, 400);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        stage.setTitle("Currency Converter");
        stage.setScene(scene);
        stage.setOnCloseRequest(e -> MariaDbJpaConnection.terminate());
        stage.show();
    }

    /** Fills the choice boxes with the currencies from the database. */
    private void loadCurrencies() {
        try {
            fromBox.getItems().setAll(controller.getCurrencies());
            toBox.getItems().setAll(fromBox.getItems());
            if (!fromBox.getItems().isEmpty()) {
                fromBox.getSelectionModel().select(0);
                toBox.getSelectionModel().select(Math.min(1, toBox.getItems().size() - 1));
            }
            showMessage("", false);
        } catch (ConverterException e) {
            showMessage(e.getMessage(), true);
        }
    }

    private void convert() {
        // if the database was not available at start, try loading the currencies again
        if (fromBox.getItems().isEmpty()) {
            loadCurrencies();
            if (fromBox.getItems().isEmpty()) {
                return;
            }
        }
        Currency from = fromBox.getValue();
        Currency to = toBox.getValue();
        try {
            double result = controller.convert(amountField.getText(),
                    from == null ? null : from.getAbbreviation(),
                    to == null ? null : to.getAbbreviation());
            resultField.setText(String.format("%.2f", result));
            showMessage(amountField.getText() + " " + from.getAbbreviation() + " = "
                    + String.format("%.2f", result) + " " + to.getAbbreviation(), false);
        } catch (ConverterException e) {
            resultField.clear();
            showMessage(e.getMessage(), true);
        }
    }

    private void showMessage(String text, boolean isError) {
        messageLabel.getStyleClass().remove("error");
        if (isError) {
            messageLabel.getStyleClass().add("error");
        }
        messageLabel.setText(text);
    }
}
