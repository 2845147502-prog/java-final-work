package com.library.ui;

import com.library.model.Book;
import com.library.model.BorrowRecord;
import com.library.model.Reader;
import com.library.service.LibraryService;
import com.library.dao.BookDAO;
import com.library.dao.ReaderDAO;
import com.library.dao.BorrowRecordDAO;
import com.library.util.DBUtil;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.List;

/**
 * 图书借阅管理系统 JavaFX界面（最终完整版）
 * 功能：图书管理/借还书/热门书籍/读者管理 + ISBN查询 + 借阅记录ID可复制 + 表格列平衡
 */
public class LibraryManagementSystemUI extends Application {
    private final LibraryService libraryService = new LibraryService();
    private final ObservableList<Book> bookData = FXCollections.observableArrayList();
    private final ObservableList<Reader> readerData = FXCollections.observableArrayList();
    private final ObservableList<BorrowRecord> recordData = FXCollections.observableArrayList();
    private final ObservableList<String> hotBookData = FXCollections.observableArrayList();

    public static void main(String[] args) {
        // 验证数据库连接
        try {
            DBUtil.getConnection().close();
            System.out.println("数据库连接成功！");
        } catch (SQLException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("初始化失败");
            alert.setContentText("数据库连接失败，请检查DBUtil配置！\n错误：" + e.getMessage());
            alert.showAndWait();
            System.exit(1);
        }
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("202408764120李贤超的图书借阅管理系统");
        BorderPane mainPane = new BorderPane();
        TabPane tabPane = new TabPane();
        mainPane.setCenter(tabPane);

        // 图书管理标签页
        Tab bookTab = new Tab("图书管理");
        bookTab.setContent(createBookManagePane());
        tabPane.getTabs().add(bookTab);

        // 借还书管理标签页
        Tab borrowReturnTab = new Tab("借还书管理");
        borrowReturnTab.setContent(createBorrowReturnPane());
        tabPane.getTabs().add(borrowReturnTab);

        // 十大热门书籍标签页
        Tab hotBookTab = new Tab("十大热门书籍");
        hotBookTab.setContent(createHotBookPane());
        tabPane.getTabs().add(hotBookTab);

        // 读者管理标签页
        Tab readerTab = new Tab("读者管理");
        readerTab.setContent(createReaderManagePane());
        tabPane.getTabs().add(readerTab);

        Scene scene = new Scene(mainPane, 1000, 600);
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.show();

        // 初始化列表数据
        refreshBookTable();
        refreshReaderTable();
    }

    // ---------------------- 图书管理面板 ----------------------
    private VBox createBookManagePane() {
        VBox vBox = new VBox(10);
        vBox.setPadding(new Insets(10));

        // ISBN查询区域
        HBox queryBox = new HBox(10);
        queryBox.setPadding(new Insets(0, 0, 10, 0));
        TextField txtQueryIsbn = new TextField();
        txtQueryIsbn.setPromptText("输入ISBN查询书籍");
        txtQueryIsbn.setPrefWidth(200);
        Button btnQueryBook = new Button("按ISBN查询");
        Button btnShowAllBook = new Button("显示全部图书");

        btnQueryBook.setOnAction(e -> {
            String isbn = txtQueryIsbn.getText().trim();
            if (isbn.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "提示", "请输入ISBN！");
                return;
            }
            try {
                Book book = new BookDAO().query(isbn);
                bookData.clear();
                if (book != null) {
                    bookData.add(book);
                    showAlert(Alert.AlertType.INFORMATION, "成功", "查询到ISBN为「" + isbn + "」的书籍！");
                } else {
                    showAlert(Alert.AlertType.INFORMATION, "提示", "未查询到ISBN为「" + isbn + "」的书籍！");
                }
            } catch (SQLException ex) {
                showAlert(Alert.AlertType.ERROR, "失败", "查询书籍失败：" + ex.getMessage());
            }
        });

        btnShowAllBook.setOnAction(e -> refreshBookTable());
        queryBox.getChildren().addAll(new Label("ISBN精准查询："), txtQueryIsbn, btnQueryBook, btnShowAllBook);

        // 图书表单
        GridPane bookForm = new GridPane();
        bookForm.setHgap(10);
        bookForm.setVgap(10);
        TextField txtIsbn = new TextField();
        TextField txtBookName = new TextField();
        TextField txtAuthor = new TextField();
        TextField txtPublisher = new TextField();
        TextField txtPrice = new TextField();
        TextField txtTotalNum = new TextField();
        TextField txtAvailableNum = new TextField();

        bookForm.add(new Label("ISBN："), 0, 0);
        bookForm.add(txtIsbn, 1, 0);
        bookForm.add(new Label("书名："), 0, 1);
        bookForm.add(txtBookName, 1, 1);
        bookForm.add(new Label("作者："), 0, 2);
        bookForm.add(txtAuthor, 1, 2);
        bookForm.add(new Label("出版社："), 0, 3);
        bookForm.add(txtPublisher, 1, 3);
        bookForm.add(new Label("价格："), 0, 4);
        bookForm.add(txtPrice, 1, 4);
        bookForm.add(new Label("总数量："), 0, 5);
        bookForm.add(txtTotalNum, 1, 5);
        bookForm.add(new Label("可借数量："), 0, 6);
        bookForm.add(txtAvailableNum, 1, 6);

        // 按钮
        Button btnAddBook = new Button("新增图书");
        btnAddBook.setOnAction(e -> addBook(txtIsbn, txtBookName, txtAuthor, txtPublisher, txtPrice, txtTotalNum, txtAvailableNum));
        Button btnUpdateBook = new Button("修改图书");
        btnUpdateBook.setOnAction(e -> updateBook(txtIsbn, txtBookName, txtAuthor, txtPublisher, txtPrice, txtTotalNum, txtAvailableNum));
        Button btnDeleteBook = new Button("删除图书");
        btnDeleteBook.setOnAction(e -> deleteBook(txtIsbn));
        Button btnRefreshBook = new Button("刷新列表");
        btnRefreshBook.setOnAction(e -> refreshBookTable());

        bookForm.add(btnAddBook, 0, 7);
        bookForm.add(btnUpdateBook, 1, 7);
        bookForm.add(btnDeleteBook, 2, 7);
        bookForm.add(btnRefreshBook, 3, 7);

        // 图书表格
        TableView<Book> bookTable = new TableView<>();
        bookTable.setPrefHeight(300);
        TableColumn<Book, String> colIsbn = new TableColumn<>("ISBN");
        colIsbn.setCellValueFactory(new PropertyValueFactory<>("isbn"));
        colIsbn.setPrefWidth(120);
        TableColumn<Book, String> colBookName = new TableColumn<>("书名");
        colBookName.setCellValueFactory(new PropertyValueFactory<>("bookName"));
        colBookName.setPrefWidth(150);
        TableColumn<Book, String> colAuthor = new TableColumn<>("作者");
        colAuthor.setCellValueFactory(new PropertyValueFactory<>("author"));
        colAuthor.setPrefWidth(100);
        TableColumn<Book, String> colPublisher = new TableColumn<>("出版社");
        colPublisher.setCellValueFactory(new PropertyValueFactory<>("publisher"));
        colPublisher.setPrefWidth(120);
        TableColumn<Book, Double> colPrice = new TableColumn<>("价格");
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colPrice.setPrefWidth(80);
        TableColumn<Book, Integer> colTotalNum = new TableColumn<>("总数量");
        colTotalNum.setCellValueFactory(new PropertyValueFactory<>("totalNum"));
        colTotalNum.setPrefWidth(80);
        TableColumn<Book, Integer> colAvailableNum = new TableColumn<>("可借数量");
        colAvailableNum.setCellValueFactory(new PropertyValueFactory<>("availableNum"));
        colAvailableNum.setPrefWidth(80);
        TableColumn<Book, Boolean> colBorrowable = new TableColumn<>("是否可借");
        colBorrowable.setCellValueFactory(new PropertyValueFactory<>("borrowable"));
        colBorrowable.setPrefWidth(80);

        bookTable.getColumns().addAll(colIsbn, colBookName, colAuthor, colPublisher, colPrice, colTotalNum, colAvailableNum, colBorrowable);
        bookTable.setItems(bookData);

        // 表格选中事件
        bookTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                txtIsbn.setText(newVal.getIsbn());
                txtBookName.setText(newVal.getBookName());
                txtAuthor.setText(newVal.getAuthor());
                txtPublisher.setText(newVal.getPublisher());
                txtPrice.setText(String.valueOf(newVal.getPrice()));
                txtTotalNum.setText(String.valueOf(newVal.getTotalNum()));
                txtAvailableNum.setText(String.valueOf(newVal.getAvailableNum()));
            }
        });

        vBox.getChildren().addAll(queryBox, bookForm, bookTable);
        return vBox;
    }

    // ---------------------- 借还书管理面板 ----------------------
    private VBox createBorrowReturnPane() {
        VBox vBox = new VBox(10);
        vBox.setPadding(new Insets(10));

        // 借书区域
        GridPane borrowPane = new GridPane();
        borrowPane.setHgap(10);
        borrowPane.setVgap(10);
        TextField txtBorrowReaderId = new TextField();
        TextField txtBorrowBookIsbn = new TextField();
        Label lblBorrowResult = new Label("借书结果：");
        borrowPane.add(new Label("读者ID："), 0, 0);
        borrowPane.add(txtBorrowReaderId, 1, 0);
        borrowPane.add(new Label("图书ISBN："), 0, 1);
        borrowPane.add(txtBorrowBookIsbn, 1, 1);

        Button btnBorrow = new Button("借书");
        btnBorrow.setOnAction(e -> {
            String result = libraryService.borrowBook(txtBorrowReaderId.getText(), txtBorrowBookIsbn.getText());
            lblBorrowResult.setText("借书结果：" + result);
            refreshBookTable();
            refreshRecordTable();
        });
        borrowPane.add(btnBorrow, 0, 2);
        borrowPane.add(lblBorrowResult, 1, 2);

        // 还书区域
        GridPane returnPane = new GridPane();
        returnPane.setHgap(10);
        returnPane.setVgap(10);
        TextField txtReturnRecordId = new TextField();
        txtReturnRecordId.setEditable(false);
        txtReturnRecordId.setFocusTraversable(true);
        txtReturnRecordId.setStyle("-fx-background-color: #f0f0f0;");
        TextField txtReturnRemark = new TextField();
        Label lblReturnResult = new Label("还书结果：");
        returnPane.add(new Label("借阅记录ID："), 0, 0);
        returnPane.add(txtReturnRecordId, 1, 0);
        returnPane.add(new Label("还书备注："), 0, 1);
        returnPane.add(txtReturnRemark, 1, 1);

        Button btnReturn = new Button("还书");
        btnReturn.setOnAction(e -> {
            String result = libraryService.returnBook(txtReturnRecordId.getText(), txtReturnRemark.getText());
            lblReturnResult.setText("还书结果：" + result);
            refreshBookTable();
            refreshRecordTable();
        });
        returnPane.add(btnReturn, 0, 2);
        returnPane.add(lblReturnResult, 1, 2);

        // 借阅记录表格
        TableView<BorrowRecord> recordTable = new TableView<>();
        recordTable.setPrefHeight(200);
        TableColumn<BorrowRecord, String> colRecordId = new TableColumn<>("记录ID");
        colRecordId.setCellValueFactory(new PropertyValueFactory<>("recordId"));
        colRecordId.setPrefWidth(120);
        TableColumn<BorrowRecord, String> colReaderId = new TableColumn<>("读者ID");
        colReaderId.setCellValueFactory(cellData ->
                cellData.getValue().getReader() != null ?
                        javafx.beans.binding.Bindings.createStringBinding(() -> cellData.getValue().getReader().getReaderId()) :
                        javafx.beans.binding.Bindings.createStringBinding(() -> "")
        );
        colReaderId.setPrefWidth(80);
        TableColumn<BorrowRecord, String> colBookIsbn = new TableColumn<>("图书ISBN");
        colBookIsbn.setCellValueFactory(cellData ->
                cellData.getValue().getBook() != null ?
                        javafx.beans.binding.Bindings.createStringBinding(() -> cellData.getValue().getBook().getIsbn()) :
                        javafx.beans.binding.Bindings.createStringBinding(() -> "")
        );
        colBookIsbn.setPrefWidth(150);
        TableColumn<BorrowRecord, String> colLendDate = new TableColumn<>("借出日期");
        colLendDate.setCellValueFactory(new PropertyValueFactory<>("lendDate"));
        colLendDate.setPrefWidth(100);
        TableColumn<BorrowRecord, String> colStatus = new TableColumn<>("状态");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setPrefWidth(80);
        TableColumn<BorrowRecord, String> colRemark = new TableColumn<>("备注");
        colRemark.setCellValueFactory(new PropertyValueFactory<>("remark"));
        colRemark.setPrefWidth(200);

        recordTable.getColumns().addAll(colRecordId, colReaderId, colBookIsbn, colLendDate, colStatus, colRemark);
        recordTable.setItems(recordData);

        // 表格选中事件（填充还书记录ID）
        recordTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                txtReturnRecordId.setText(newVal.getRecordId());
            }
        });

        Button btnRefreshRecord = new Button("刷新借阅记录");
        btnRefreshRecord.setOnAction(e -> refreshRecordTable());

        vBox.getChildren().addAll(
                new Label("=== 借书操作 ==="), borrowPane,
                new Label("=== 还书操作 ==="), returnPane,
                btnRefreshRecord, recordTable
        );
        return vBox;
    }

    // ---------------------- 热门书籍面板 ----------------------
    private VBox createHotBookPane() {
        VBox vBox = new VBox(10);
        vBox.setPadding(new Insets(10));

        ListView<String> hotBookList = new ListView<>();
        hotBookList.setItems(hotBookData);
        hotBookList.setPrefHeight(400);

        Button btnRefreshHotBook = new Button("刷新十大热门书籍");
        btnRefreshHotBook.setOnAction(e -> {
            List<Object[]> hotBooks = libraryService.getHotBooksTop10();
            hotBookData.clear();
            if (hotBooks != null && !hotBooks.isEmpty()) {
                hotBookData.add("排名\tISBN\t\t书名\t\t借阅次数");
                hotBookData.add("----------------------------------------");
                int rank = 1;
                for (Object[] book : hotBooks) {
                    hotBookData.add(rank + "\t" + book[0] + "\t" + book[1] + "\t" + book[2]);
                    rank++;
                }
            } else {
                hotBookData.add("暂无热门书籍数据！");
            }
        });

        vBox.getChildren().addAll(btnRefreshHotBook, hotBookList);
        return vBox;
    }

    // ---------------------- 读者管理面板 ----------------------
    private VBox createReaderManagePane() {
        VBox vBox = new VBox(10);
        vBox.setPadding(new Insets(10));

        GridPane readerForm = new GridPane();
        readerForm.setHgap(10);
        readerForm.setVgap(10);
        TextField txtReaderId = new TextField();
        TextField txtReaderName = new TextField();
        ComboBox<String> cbReaderType = new ComboBox<>();
        cbReaderType.getItems().addAll("本科生", "研究生", "教师");

        readerForm.add(new Label("读者ID："), 0, 0);
        readerForm.add(txtReaderId, 1, 0);
        readerForm.add(new Label("姓名："), 0, 1);
        readerForm.add(txtReaderName, 1, 1);
        readerForm.add(new Label("读者类型："), 0, 2);
        readerForm.add(cbReaderType, 1, 2);

        Button btnAddReader = new Button("新增读者");
        btnAddReader.setOnAction(e -> addReader(txtReaderId, txtReaderName, cbReaderType));
        Button btnDeleteReader = new Button("删除读者");
        btnDeleteReader.setOnAction(e -> deleteReader(txtReaderId));
        Button btnRefreshReader = new Button("刷新列表");
        btnRefreshReader.setOnAction(e -> refreshReaderTable());

        readerForm.add(btnAddReader, 0, 3);
        readerForm.add(btnDeleteReader, 1, 3);
        readerForm.add(btnRefreshReader, 2, 3);

        TableView<Reader> readerTable = new TableView<>();
        readerTable.setPrefHeight(300);
        TableColumn<Reader, String> colRId = new TableColumn<>("读者ID");
        colRId.setCellValueFactory(new PropertyValueFactory<>("readerId"));
        colRId.setPrefWidth(100);
        TableColumn<Reader, String> colRName = new TableColumn<>("姓名");
        colRName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colRName.setPrefWidth(100);
        TableColumn<Reader, Integer> colBorrowedNum = new TableColumn<>("已借数量");
        colBorrowedNum.setCellValueFactory(new PropertyValueFactory<>("borrowedNum"));
        colBorrowedNum.setPrefWidth(100);
        TableColumn<Reader, Integer> colMaxBorrow = new TableColumn<>("最大可借数");
        colMaxBorrow.setCellValueFactory(new PropertyValueFactory<>("maxBorrowNum"));
        colMaxBorrow.setPrefWidth(100);

        readerTable.getColumns().addAll(colRId, colRName, colBorrowedNum, colMaxBorrow);
        readerTable.setItems(readerData);

        // 表格选中事件
        readerTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                txtReaderId.setText(newVal.getReaderId());
                txtReaderName.setText(newVal.getName());
                if (newVal instanceof com.library.model.UndergraduateReader) {
                    cbReaderType.setValue("本科生");
                } else if (newVal instanceof com.library.model.GraduateReader) {
                    cbReaderType.setValue("研究生");
                } else if (newVal instanceof com.library.model.TeacherReader) {
                    cbReaderType.setValue("教师");
                }
            }
        });

        vBox.getChildren().addAll(readerForm, readerTable);
        return vBox;
    }

    // ---------------------- 工具方法 ----------------------
    private void addBook(TextField... fields) {
        try {
            Book book = new Book(
                    fields[0].getText(), fields[1].getText(), fields[2].getText(),
                    fields[3].getText(), Double.parseDouble(fields[4].getText()),
                    Integer.parseInt(fields[5].getText()), Integer.parseInt(fields[6].getText())
            );
            new BookDAO().add(book);
            showAlert(Alert.AlertType.INFORMATION, "成功", "新增图书成功！");
            refreshBookTable();
            clearFields(fields);
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "失败", "新增图书失败：" + e.getMessage());
        }
    }

    private void updateBook(TextField... fields) {
        try {
            Book book = new Book(
                    fields[0].getText(), fields[1].getText(), fields[2].getText(),
                    fields[3].getText(), Double.parseDouble(fields[4].getText()),
                    Integer.parseInt(fields[5].getText()), Integer.parseInt(fields[6].getText())
            );
            new BookDAO().update(book);
            showAlert(Alert.AlertType.INFORMATION, "成功", "修改图书成功！");
            refreshBookTable();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "失败", "修改图书失败：" + e.getMessage());
        }
    }

    private void deleteBook(TextField txtIsbn) {
        try {
            new BookDAO().delete(txtIsbn.getText());
            showAlert(Alert.AlertType.INFORMATION, "成功", "删除图书成功！");
            refreshBookTable();
            txtIsbn.clear();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "失败", "删除图书失败：" + e.getMessage());
        }
    }

    private void addReader(TextField txtId, TextField txtName, ComboBox<String> cbType) {
        try {
            Reader reader;
            String type = cbType.getValue();
            if (type == null) {
                showAlert(Alert.AlertType.ERROR, "失败", "请选择读者类型！");
                return;
            }
            switch (type) {
                case "本科生":
                    reader = new com.library.model.UndergraduateReader(txtId.getText(), txtName.getText());
                    break;
                case "研究生":
                    reader = new com.library.model.GraduateReader(txtId.getText(), txtName.getText());
                    break;
                case "教师":
                    reader = new com.library.model.TeacherReader(txtId.getText(), txtName.getText());
                    break;
                default:
                    showAlert(Alert.AlertType.ERROR, "失败", "无效的读者类型！");
                    return;
            }
            new ReaderDAO().add(reader);
            showAlert(Alert.AlertType.INFORMATION, "成功", "新增读者成功！");
            refreshReaderTable();
            clearFields(txtId, txtName);
            cbType.setValue(null);
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "失败", "新增读者失败：" + e.getMessage());
        }
    }

    private void deleteReader(TextField txtId) {
        try {
            new ReaderDAO().delete(txtId.getText());
            showAlert(Alert.AlertType.INFORMATION, "成功", "删除读者成功！");
            refreshReaderTable();
            txtId.clear();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "失败", "删除读者失败：" + e.getMessage());
        }
    }

    private void refreshBookTable() {
        try {
            bookData.clear();
            bookData.addAll(new BookDAO().queryAll());
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "失败", "刷新图书列表失败：" + e.getMessage());
        }
    }

    private void refreshReaderTable() {
        try {
            readerData.clear();
            readerData.addAll(new ReaderDAO().queryAll());
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "失败", "刷新读者列表失败：" + e.getMessage());
        }
    }

    private void refreshRecordTable() {
        try {
            recordData.clear();
            recordData.addAll(new BorrowRecordDAO().queryAll());
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "失败", "刷新借阅记录失败：" + e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void clearFields(TextField... fields) {
        for (TextField field : fields) {
            field.clear();
        }
    }
}