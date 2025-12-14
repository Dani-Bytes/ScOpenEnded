package org.example.scoel053;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

/**
 * Controller class for the Ticket Machine application.
 * This controller handles all user interactions and business logic for
 * purchasing train or bus tickets.
 * 
 * <p>The controller implements {@link Initializable} to set up initial values
 * and configurations when the FXML is loaded.</p>
 * 
 * <h2>Features:</h2>
 * <ul>
 *   <li>Transport type selection (Train/Bus) with different destinations</li>
 *   <li>Dynamic price calculation based on destination, ticket type, and passenger category</li>
 *   <li>Quantity selection with spinner control</li>
 *   <li>Purchase confirmation with detailed receipt generation</li>
 *   <li>Form validation and status messages</li>
 * </ul>
 * 
 * @author SCOEL053 Lab
 * @version 1.0
 * @see javafx.fxml.Initializable
 */
public class HelloController implements Initializable {

    // ==================== FXML UI Components ====================
    
    /** Radio button for selecting train as transport type */
    @FXML
    private RadioButton trainRadio;
    
    /** Radio button for selecting bus as transport type */
    @FXML
    private RadioButton busRadio;
    
    /** Toggle group for transport type radio buttons */
    @FXML
    private ToggleGroup transportGroup;
    
    /** ComboBox for selecting destination */
    @FXML
    private ComboBox<String> destinationCombo;
    
    /** Radio button for one-way ticket */
    @FXML
    private RadioButton oneWayRadio;
    
    /** Radio button for return ticket */
    @FXML
    private RadioButton returnRadio;
    
    /** Toggle group for ticket type radio buttons */
    @FXML
    private ToggleGroup ticketTypeGroup;
    
    /** ComboBox for selecting passenger category */
    @FXML
    private ComboBox<String> passengerCombo;
    
    /** Spinner for selecting ticket quantity */
    @FXML
    private Spinner<Integer> quantitySpinner;
    
    /** Label displaying the calculated total price */
    @FXML
    private Label priceLabel;
    
    /** Label displaying the money inserted by user */
    @FXML
    private Label insertedLabel;
    
    /** Label displaying the change due to user */
    @FXML
    private Label changeLabel;
    
    /** Button to confirm ticket purchase */
    @FXML
    private Button purchaseButton;
    
    /** Button to reset the form */
    @FXML
    private Button resetButton;
    
    /** TextArea displaying the purchase receipt */
    @FXML
    private TextArea receiptArea;
    
    /** Label displaying status messages */
    @FXML
    private Label statusLabel;

    // ==================== Data Collections ====================
    
    /**
     * Observable list of train destinations with their base prices.
     * Format: "Destination - $Price"
     */
    private final ObservableList<String> trainDestinations = FXCollections.observableArrayList(
            "New York - $45.00",
            "Los Angeles - $85.00",
            "Chicago - $55.00",
            "Houston - $65.00",
            "Miami - $75.00",
            "Seattle - $90.00",
            "Boston - $40.00",
            "Denver - $70.00"
    );

    /**
     * Observable list of bus destinations with their base prices.
     * Bus tickets are generally cheaper than train tickets.
     * Format: "Destination - $Price"
     */
    private final ObservableList<String> busDestinations = FXCollections.observableArrayList(
            "New York - $25.00",
            "Los Angeles - $55.00",
            "Chicago - $35.00",
            "Houston - $40.00",
            "Miami - $45.00",
            "Seattle - $60.00",
            "Boston - $22.00",
            "Denver - $48.00"
    );

    /** Counter to track total tickets sold in the session */
    private int ticketsSold = 0;
    
    /** Accumulator for total revenue in the session */
    private double totalRevenue = 0.0;
    
    /** Amount of money inserted by the user */
    private double moneyInserted = 0.0;

    // ==================== Initialization ====================
    
    /**
     * Initializes the controller after its root element has been completely processed.
     * This method sets up:
     * <ul>
     *   <li>Spinner value factory with range 1-10</li>
     *   <li>Default selections for passenger type</li>
     *   <li>Listener for quantity changes</li>
     *   <li>Initial button states</li>
     * </ul>
     * 
     * @param url The location used to resolve relative paths for the root object, or null
     * @param resourceBundle The resources used to localize the root object, or null
     */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Configure the quantity spinner with value factory
        SpinnerValueFactory<Integer> valueFactory = 
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10, 1);
        quantitySpinner.setValueFactory(valueFactory);
        
        // Add listener to spinner for real-time price updates
        quantitySpinner.valueProperty().addListener((obs, oldVal, newVal) -> calculatePrice());
        
        // Set default passenger type selection
        passengerCombo.getSelectionModel().selectFirst();
        
        // Disable purchase button initially until selections are complete
        purchaseButton.setDisable(true);
        
        // Set initial status message
        updateStatus("Welcome! Please select transport type to begin.", "info");
    }

    // ==================== Event Handlers ====================
    
    /**
     * Handles the transport type change event.
     * Updates the destination ComboBox with appropriate destinations
     * based on whether Train or Bus is selected.
     * 
     * <p>This method is called when user clicks on Train or Bus radio button.</p>
     */
    @FXML
    protected void onTransportTypeChanged() {
        // Clear previous destination selection
        destinationCombo.getSelectionModel().clearSelection();
        
        if (trainRadio.isSelected()) {
            destinationCombo.setItems(trainDestinations);
            updateStatus("Train selected. Choose your destination.", "info");
        } else if (busRadio.isSelected()) {
            destinationCombo.setItems(busDestinations);
            updateStatus("Bus selected. Choose your destination.", "info");
        }
        
        // Recalculate price after transport type change
        calculatePrice();
    }

    /**
     * Handles selection changes in ComboBoxes and RadioButtons.
     * Triggers price recalculation whenever any selection changes.
     * 
     * <p>This method is bound to multiple controls via onAction in FXML.</p>
     */
    @FXML
    protected void onSelectionChanged() {
        calculatePrice();
    }

    /**
     * Handles the purchase button click event.
     * Validates all selections, processes the purchase, generates a receipt,
     * and updates session statistics.
     * 
     * <p>The method performs the following steps:</p>
     * <ol>
     *   <li>Validates that all required fields are selected</li>
     *   <li>Validates sufficient money has been inserted</li>
     *   <li>Calculates the final price and change</li>
     *   <li>Generates a formatted receipt with all purchase details</li>
     *   <li>Updates session statistics (tickets sold, revenue)</li>
     *   <li>Displays confirmation message with change</li>
     * </ol>
     */
    @FXML
    protected void onPurchaseButtonClick() {
        // Validate selections
        if (!validateSelections()) {
            showAlert(Alert.AlertType.WARNING, "Incomplete Selection", 
                    "Please complete all selections before purchasing.");
            return;
        }
        
        // Calculate total price
        double totalPrice = calculateFinalPrice();
        
        // Validate sufficient money inserted
        if (moneyInserted < totalPrice) {
            double needed = totalPrice - moneyInserted;
            showAlert(Alert.AlertType.WARNING, "Insufficient Funds", 
                    String.format("Please insert $%.2f more.\n\nTotal Price: $%.2f\nInserted: $%.2f", 
                            needed, totalPrice, moneyInserted));
            updateStatus(String.format("⚠️ Need $%.2f more!", needed), "error");
            return;
        }
        
        // Get current values
        String transportType = trainRadio.isSelected() ? "Train" : "Bus";
        String destination = extractDestinationName(destinationCombo.getValue());
        String ticketType = oneWayRadio.isSelected() ? "One-Way" : "Return";
        String passengerType = passengerCombo.getValue();
        int quantity = quantitySpinner.getValue();
        double change = moneyInserted - totalPrice;
        
        // Update statistics
        ticketsSold += quantity;
        totalRevenue += totalPrice;
        
        // Generate receipt
        String receipt = generateReceipt(transportType, destination, ticketType, 
                passengerType, quantity, totalPrice, moneyInserted, change);
        receiptArea.setText(receipt);
        
        // Reset money tracking
        moneyInserted = 0.0;
        updateMoneyDisplay();
        
        // Show success message
        String changeMsg = change > 0 ? String.format("\n\n💵 Your change: $%.2f", change) : "";
        updateStatus("✅ Purchase successful! " + quantity + " ticket(s) purchased." + 
                (change > 0 ? String.format(" Change: $%.2f", change) : ""), "success");
        
        // Show confirmation dialog
        showAlert(Alert.AlertType.INFORMATION, "Purchase Successful", 
                "Your " + quantity + " " + transportType.toLowerCase() + " ticket(s) to " + 
                destination + " have been purchased!\n\nTotal: $" + String.format("%.2f", totalPrice) + 
                changeMsg);
    }
    
    /**
     * Handles money insertion when coin or bill buttons are clicked.
     * Extracts the denomination from button text and adds to inserted amount.
     * 
     * @param event the action event from the button click
     */
    @FXML
    protected void onInsertMoney(javafx.event.ActionEvent event) {
        // Get the button that was clicked
        Button button = (Button) event.getSource();
        String amountText = button.getText();
        
        // Extract the numeric value (remove $ and parse)
        try {
            String numericValue = amountText.replace("$", "");
            double amount = Double.parseDouble(numericValue);
            
            // Add to inserted money
            moneyInserted += amount;
            updateMoneyDisplay();
            
            // Update status
            updateStatus(String.format("✅ Inserted $%.2f - Total: $%.2f", amount, moneyInserted), "success");
            
            // Check if purchase can be enabled
            validatePurchaseButton();
            
        } catch (NumberFormatException e) {
            System.err.println("Error parsing money amount: " + e.getMessage());
        }
    }
    
    /**
     * Handles the return money button click.
     * Returns all inserted money to the user and resets the counter.
     */
    @FXML
    protected void onReturnMoney() {
        if (moneyInserted > 0) {
            showAlert(Alert.AlertType.INFORMATION, "Money Returned", 
                    String.format("Returning $%.2f\n\nThank you!", moneyInserted));
            updateStatus(String.format("💰 Returned $%.2f", moneyInserted), "info");
            moneyInserted = 0.0;
            updateMoneyDisplay();
            validatePurchaseButton();
        } else {
            updateStatus("No money to return", "info");
        }
    }

    /**
     * Handles the reset button click event.
     * Clears all selections and resets the form to its initial state.
     * 
     * <p>This method resets:</p>
     * <ul>
     *   <li>Transport type selection</li>
     *   <li>Destination selection</li>
     *   <li>Ticket type to One-Way</li>
     *   <li>Passenger type to first option</li>
     *   <li>Quantity to 1</li>
     *   <li>Price display to $0.00</li>
     *   <li>Money inserted to $0.00</li>
     *   <li>Receipt area</li>
     * </ul>
     */
    @FXML
    protected void onResetButtonClick() {
        // Return money if any was inserted
        if (moneyInserted > 0) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Money Inserted");
            confirm.setHeaderText(null);
            confirm.setContentText(String.format("You have $%.2f inserted.\nDo you want to return it?", moneyInserted));
            
            if (confirm.showAndWait().get() == ButtonType.OK) {
                onReturnMoney();
            }
        }
        
        // Clear transport type selection
        transportGroup.selectToggle(null);
        
        // Clear and reset destination combo
        destinationCombo.getSelectionModel().clearSelection();
        destinationCombo.setItems(FXCollections.observableArrayList());
        
        // Reset ticket type to one-way
        oneWayRadio.setSelected(true);
        
        // Reset passenger type to first option
        passengerCombo.getSelectionModel().selectFirst();
        
        // Reset quantity to 1
        quantitySpinner.getValueFactory().setValue(1);
        
        // Reset price display
        priceLabel.setText("$0.00");
        
        // Reset money tracking
        moneyInserted = 0.0;
        updateMoneyDisplay();
        
        // Clear receipt area
        receiptArea.clear();
        
        // Disable purchase button
        purchaseButton.setDisable(true);
        
        // Update status
        updateStatus("Form reset. Please select transport type to begin.", "info");
    }

    // ==================== Helper Methods ====================
    
    /**
     * Calculates and displays the total price based on current selections.
     * The price calculation considers:
     * <ul>
     *   <li>Base price from destination</li>
     *   <li>Return ticket multiplier (1.8x for return trips)</li>
     *   <li>Passenger discount (Child: 50%, Senior: 30%)</li>
     *   <li>Quantity multiplier</li>
     * </ul>
     */
    private void calculatePrice() {
        double totalPrice = calculateFinalPrice();
        priceLabel.setText(String.format("$%.2f", totalPrice));
        
        // Update change display
        updateMoneyDisplay();
        
        // Validate purchase button state
        validatePurchaseButton();
        
        if (validateSelections() && totalPrice > 0) {
            if (moneyInserted >= totalPrice) {
                updateStatus(String.format("✅ Ready to purchase! Change: $%.2f", moneyInserted - totalPrice), "ready");
            } else {
                updateStatus(String.format("💵 Insert $%.2f to purchase", totalPrice - moneyInserted), "info");
            }
        }
    }
    
    /**
     * Updates the money insertion display labels showing inserted amount and change.
     */
    private void updateMoneyDisplay() {
        insertedLabel.setText(String.format("$%.2f", moneyInserted));
        
        double totalPrice = calculateFinalPrice();
        double change = moneyInserted - totalPrice;
        changeLabel.setText(String.format("$%.2f", Math.max(0, change)));
    }
    
    /**
     * Validates whether the purchase button should be enabled.
     * Requires valid selections AND sufficient money inserted.
     */
    private void validatePurchaseButton() {
        boolean selectionsValid = validateSelections();
        double totalPrice = calculateFinalPrice();
        boolean sufficientFunds = moneyInserted >= totalPrice && totalPrice > 0;
        
        purchaseButton.setDisable(!(selectionsValid && sufficientFunds));
    }

    /**
     * Calculates the final price based on all current selections.
     * 
     * @return the calculated total price, or 0.0 if selections are incomplete
     */
    private double calculateFinalPrice() {
        // Check if destination is selected
        if (destinationCombo.getValue() == null) {
            return 0.0;
        }
        
        // Extract base price from destination string
        double basePrice = extractPrice(destinationCombo.getValue());
        
        // Apply return ticket multiplier (80% more for round trip)
        if (returnRadio.isSelected()) {
            basePrice *= 1.8;
        }
        
        // Apply passenger category discount
        String passengerType = passengerCombo.getValue();
        if (passengerType != null) {
            if (passengerType.contains("Child")) {
                basePrice *= 0.5;  // 50% discount
            } else if (passengerType.contains("Senior")) {
                basePrice *= 0.7;  // 30% discount
            }
        }
        
        // Apply quantity multiplier
        int quantity = quantitySpinner.getValue();
        return basePrice * quantity;
    }

    /**
     * Extracts the numerical price from a destination string.
     * 
     * @param destinationString the destination string in format "City - $XX.XX"
     * @return the extracted price as a double, or 0.0 if parsing fails
     */
    private double extractPrice(String destinationString) {
        try {
            // Extract price after '$' symbol
            int dollarIndex = destinationString.indexOf('$');
            if (dollarIndex != -1) {
                String priceStr = destinationString.substring(dollarIndex + 1);
                return Double.parseDouble(priceStr);
            }
        } catch (NumberFormatException e) {
            System.err.println("Error parsing price: " + e.getMessage());
        }
        return 0.0;
    }

    /**
     * Extracts the destination name from a destination string.
     * 
     * @param destinationString the destination string in format "City - $XX.XX"
     * @return the city name, or the original string if parsing fails
     */
    private String extractDestinationName(String destinationString) {
        if (destinationString != null && destinationString.contains(" - ")) {
            return destinationString.split(" - ")[0];
        }
        return destinationString;
    }

    /**
     * Validates that all required selections have been made.
     * 
     * @return true if all selections are valid, false otherwise
     */
    private boolean validateSelections() {
        return (trainRadio.isSelected() || busRadio.isSelected()) &&
               destinationCombo.getValue() != null &&
               passengerCombo.getValue() != null &&
               quantitySpinner.getValue() != null;
    }

    /**
     * Generates a formatted receipt string for the purchase.
     * 
     * @param transportType the type of transport (Train/Bus)
     * @param destination the destination city
     * @param ticketType the ticket type (One-Way/Return)
     * @param passengerType the passenger category
     * @param quantity the number of tickets
     * @param totalPrice the total price
     * @param moneyPaid the amount of money paid
     * @param change the change returned
     * @return a formatted receipt string
     */
    private String generateReceipt(String transportType, String destination, 
            String ticketType, String passengerType, int quantity, double totalPrice,
            double moneyPaid, double change) {
        
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        
        StringBuilder receipt = new StringBuilder();
        receipt.append("═══════════════════════════════════\n");
        receipt.append("        🎫 TICKET RECEIPT 🎫        \n");
        receipt.append("═══════════════════════════════════\n");
        receipt.append(String.format("Date: %s\n", now.format(formatter)));
        receipt.append("-----------------------------------\n");
        receipt.append(String.format("Transport:   %s %s\n", 
                transportType.equals("Train") ? "🚂" : "🚌", transportType));
        receipt.append(String.format("To:          %s\n", destination));
        receipt.append(String.format("Ticket Type: %s\n", ticketType));
        receipt.append(String.format("Passenger:   %s\n", passengerType));
        receipt.append(String.format("Quantity:    %d ticket(s)\n", quantity));
        receipt.append("-----------------------------------\n");
        receipt.append(String.format("Ticket Price: $%.2f\n", totalPrice));
        receipt.append(String.format("Money Paid:   $%.2f\n", moneyPaid));
        receipt.append(String.format("Change:       $%.2f\n", change));
        receipt.append("-----------------------------------\n");
        receipt.append(String.format("TOTAL PAID:   $%.2f\n", totalPrice));
        receipt.append("═══════════════════════════════════\n");
        receipt.append("    Thank you for your purchase!   \n");
        receipt.append(String.format("Session Stats: %d tickets | $%.2f\n", 
                ticketsSold, totalRevenue));
        
        return receipt.toString();
    }

    /**
     * Updates the status label with a message and appropriate styling.
     * 
     * @param message the status message to display
     * @param type the type of message ("info", "success", "ready", or "error")
     */
    private void updateStatus(String message, String type) {
        statusLabel.setText(message);
        
        // Apply color based on message type
        switch (type) {
            case "success":
                statusLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #2ecc71; -fx-font-weight: bold;");
                break;
            case "ready":
                statusLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #2ecc71; -fx-font-style: italic;");
                break;
            case "error":
                statusLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                break;
            default: // info
                statusLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #f1c40f; -fx-font-style: italic;");
                break;
        }
    }

    /**
     * Displays an alert dialog with the specified type, title, and content.
     * 
     * @param alertType the type of alert (INFORMATION, WARNING, ERROR, etc.)
     * @param title the title of the alert dialog
     * @param content the content message of the alert
     */
    private void showAlert(Alert.AlertType alertType, String title, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}