module org.example.scoel053 {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.scoel053 to javafx.fxml;
    exports org.example.scoel053;
}