/**
 * 
 */
/**
 * 
 */
module tiriguarda {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.logging;
    requires java.sql;
    requires javafx.graphics;
	requires kernel;
	requires layout;
	requires io;

    opens it.tiriguarda.controller.app to javafx.fxml;
    opens it.tiriguarda.controller.graphic to javafx.fxml;
    
    opens it.tiriguarda.main to javafx.graphics;
    
}