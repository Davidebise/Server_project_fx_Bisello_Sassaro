module org.example.server_project_fx_bisello_sassaro {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.server_project_fx_bisello_sassaro to javafx.fxml;
    exports org.example.server_project_fx_bisello_sassaro;
}