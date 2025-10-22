module com.chesssi {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires com.google.gson;

    opens com.chesssi to javafx.fxml;
    opens com.chesssi.controller to javafx.fxml;
    opens com.chesssi.network to com.google.gson;
    
    exports com.chesssi;
    exports com.chesssi.model;
    exports com.chesssi.controller;
    exports com.chesssi.engine;
    exports com.chesssi.service;
    exports com.chesssi.network;
}