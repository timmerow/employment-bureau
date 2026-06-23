package util;

import javafx.scene.control.Label;
import javafx.scene.control.TableView;

public class TableViewUtil {

    private TableViewUtil() {
    }

    public static void setNoDataPlaceholder(TableView<?> tableView) {
        tableView.setPlaceholder(new Label("Нет данных"));
    }
}
