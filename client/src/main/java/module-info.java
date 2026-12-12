module client {

    requires static lombok;
    requires java.net.http;
    requires com.fasterxml.jackson.annotation;
    requires com.fasterxml.jackson.core;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.datatype.jsr310;

    opens pl.edu.pwr.hyartsev.jp.client.web.rawdto to com.fasterxml.jackson.databind;
    opens pl.edu.pwr.hyartsev.jp.client.repository to com.fasterxml.jackson.databind;

    exports pl.edu.pwr.hyartsev.jp.client.model;
    exports pl.edu.pwr.hyartsev.jp.client.service;
}