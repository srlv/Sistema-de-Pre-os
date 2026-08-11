
package br.com.sistemaprecos.view;

import br.com.sistemaprecos.dao.CategoriaDAO;
import br.com.sistemaprecos.dao.ProdutoDAO;
import br.com.sistemaprecos.model.Categoria;
import br.com.sistemaprecos.model.Produto;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.text.NumberFormat;
import java.util.Locale;

public class Dashboard {

    // ==================================================
    // DAOs
    // ==================================================

    private final ProdutoDAO produtoDAO =
            new ProdutoDAO();

    private final CategoriaDAO categoriaDAO =
            new CategoriaDAO();


    // ==================================================
    // COMPONENTES
    // ==================================================

    private final TableView<Produto> tabela =
            new TableView<>();

    private final ObservableList<Produto> produtos =
            FXCollections.observableArrayList();

    private final TextField campoPesquisa =
            new TextField();

    private final ComboBox<Categoria> comboCategoria =
            new ComboBox<>();

    private final NumberFormat moeda =
            NumberFormat.getCurrencyInstance(
                    new Locale("pt", "BR")
            );


    // ==================================================
    // ABRIR DASHBOARD
    // ==================================================

    public void abrir() {

        Stage stage = new Stage();


        // ==================================================
        // MENU LATERAL
        // ==================================================

        Label logo =
                new Label("💰");

        logo.getStyleClass()
                .add("logo");


        Label nomeSistema =
                new Label("Sistema de Preços");

        nomeSistema.getStyleClass()
                .add("nome-sistema");


        Button botaoProdutos =
                new Button("📦  Produtos");

        botaoProdutos.getStyleClass()
                .add("botao-menu");


        VBox menu =
                new VBox(
                        15,
                        logo,
                        nomeSistema,
                        botaoProdutos
                );

        menu.setPadding(
                new Insets(
                        30,
                        20,
                        20,
                        20
                )
        );

        menu.setPrefWidth(220);

        menu.getStyleClass()
                .add("menu-lateral");


        // ==================================================
        // TÍTULO
        // ==================================================

        Label titulo =
                new Label("Produtos");

        titulo.getStyleClass()
                .add("titulo");


        Label subtitulo =
                new Label(
                        "Consulte e gerencie os preços dos produtos."
                );

        subtitulo.getStyleClass()
                .add("subtitulo");


        VBox cabecalho =
                new VBox(
                        5,
                        titulo,
                        subtitulo
                );


        // ==================================================
        // PESQUISA
        // ==================================================

        campoPesquisa.setPromptText(
                "Pesquisar produto..."
        );

        campoPesquisa.setPrefWidth(350);


        // ==================================================
        // CATEGORIAS
        // ==================================================

        comboCategoria.setPromptText(
                "Todas as categorias"
        );

        comboCategoria.setPrefWidth(220);


        // Categoria padrão
        Categoria todas =
                new Categoria(
                        0,
                        "Todas as categorias"
                );

        comboCategoria.getItems()
                .add(todas);


        // Carrega categorias do banco
        comboCategoria.getItems()
                .addAll(
                        categoriaDAO.listar()
                );


        // Seleciona "Todas"
        comboCategoria.setValue(todas);


        // ==================================================
        // LISTENER DA PESQUISA
        // ==================================================

        campoPesquisa.textProperty()
                .addListener(
                        (observable, antigo, novo) ->
                                aplicarFiltros()
                );


        // ==================================================
        // LISTENER DA CATEGORIA
        // ==================================================

        comboCategoria.valueProperty()
                .addListener(
                        (observable, antigo, novo) ->
                                aplicarFiltros()
                );


        // ==================================================
        // BOTÃO ADICIONAR
        // ==================================================

        Button adicionar =
                new Button(
                        "+ Adicionar produto"
                );

        adicionar.getStyleClass()
                .add("botao-principal");


        adicionar.setOnAction(event -> {

            ProdutoForm.abrir(null);

            aplicarFiltros();
        });


        // ==================================================
        // BARRA DE PESQUISA
        // ==================================================

        HBox barra =
                new HBox(
                        15,
                        campoPesquisa,
                        comboCategoria,
                        adicionar
                );

        barra.setAlignment(
                Pos.CENTER_LEFT
        );


        // ==================================================
        // TABELA
        // ==================================================

        criarTabela();


        // ==================================================
        // BOTÕES DE AÇÃO
        // ==================================================

        Button editar =
                new Button("Editar");


        Button excluir =
                new Button("Excluir");


        // ==================================================
        // EDITAR
        // ==================================================

        editar.setOnAction(event -> {

            Produto selecionado =
                    tabela.getSelectionModel()
                            .getSelectedItem();


            if (selecionado == null) {

                mostrarAlerta(
                        Alert.AlertType.WARNING,
                        "Selecione um produto para editar."
                );

                return;
            }


            ProdutoForm.abrir(
                    selecionado
            );


            aplicarFiltros();
        });


        // ==================================================
        // EXCLUIR
        // ==================================================

        excluir.setOnAction(event -> {

            Produto selecionado =
                    tabela.getSelectionModel()
                            .getSelectedItem();


            if (selecionado == null) {

                mostrarAlerta(
                        Alert.AlertType.WARNING,
                        "Selecione um produto para excluir."
                );

                return;
            }


            Alert confirmacao =
                    new Alert(
                            Alert.AlertType.CONFIRMATION
                    );


            confirmacao.setTitle(
                    "Excluir produto"
            );


            confirmacao.setHeaderText(
                    "Deseja excluir este produto?"
            );


            confirmacao.setContentText(
                    selecionado.getNome()
            );


            confirmacao.showAndWait()
                    .ifPresent(resposta -> {

                        if (resposta ==
                                javafx.scene.control.ButtonType.OK) {

                            produtoDAO.excluir(
                                    selecionado.getId()
                            );

                            aplicarFiltros();
                        }

                    });
        });


        // ==================================================
        // ÁREA DE AÇÕES
        // ==================================================

        HBox acoes =
                new HBox(
                        10,
                        editar,
                        excluir
                );

        acoes.setAlignment(
                Pos.CENTER_RIGHT
        );


        // ==================================================
        // CONTEÚDO
        // ==================================================

        VBox conteudo =
                new VBox(
                        25,
                        cabecalho,
                        barra,
                        tabela,
                        acoes
                );


        conteudo.setPadding(
                new Insets(35)
        );


        conteudo.getStyleClass()
                .add("conteudo");


        VBox.setVgrow(
                tabela,
                javafx.scene.layout.Priority.ALWAYS
        );


        // ==================================================
        // LAYOUT PRINCIPAL
        // ==================================================

        BorderPane principal =
                new BorderPane();


        principal.setLeft(
                menu
        );


        principal.setCenter(
                conteudo
        );


        // ==================================================
        // CENA
        // ==================================================

        Scene cena =
                new Scene(
                        principal,
                        1100,
                        700
                );


        // ==================================================
        // CSS
        // ==================================================

        String css =
                getClass()
                        .getResource(
                                "/style.css"
                        )
                        .toExternalForm();


        cena.getStylesheets()
                .add(css);


        // ==================================================
        // CONFIGURAÇÃO DA JANELA
        // ==================================================

        stage.setTitle(
                "Sistema de Preços"
        );


        stage.setScene(
                cena
        );


        stage.show();


        // ==================================================
        // CARREGAMENTO INICIAL
        // ==================================================

        aplicarFiltros();
    }


    // ==================================================
    // CRIAR TABELA
    // ==================================================

    private void criarTabela() {

        // --------------------------------------------------
        // ID
        // --------------------------------------------------

        TableColumn<Produto, Integer> colunaId =
                new TableColumn<>("ID");


        colunaId.setCellValueFactory(
                new PropertyValueFactory<>("id")
        );


        colunaId.setPrefWidth(60);


        // --------------------------------------------------
        // PRODUTO
        // --------------------------------------------------

        TableColumn<Produto, String> colunaNome =
                new TableColumn<>("Produto");


        colunaNome.setCellValueFactory(
                new PropertyValueFactory<>("nome")
        );


        colunaNome.setPrefWidth(300);


        // --------------------------------------------------
        // CATEGORIA
        // --------------------------------------------------

        TableColumn<Produto, String> colunaCategoria =
                new TableColumn<>("Categoria");


        colunaCategoria.setCellValueFactory(
                produto ->
                        new javafx.beans.property.SimpleStringProperty(
                                produtoDAO.buscarNomeCategoria(
                                        produto.getValue()
                                                .getCategoriaId()
                                )
                        )
        );


        colunaCategoria.setPrefWidth(200);


        // --------------------------------------------------
        // PREÇO
        // --------------------------------------------------

        TableColumn<Produto, Double> colunaPreco =
                new TableColumn<>("Preço");


        colunaPreco.setCellValueFactory(
                new PropertyValueFactory<>("preco")
        );


        colunaPreco.setCellFactory(
                coluna ->
                        new TableCell<Produto, Double>() {

                            @Override
                            protected void updateItem(
                                    Double preco,
                                    boolean vazio
                            ) {

                                super.updateItem(
                                        preco,
                                        vazio
                                );


                                if (
                                        vazio ||
                                        preco == null
                                ) {

                                    setText(null);

                                } else {

                                    setText(
                                            moeda.format(
                                                    preco
                                            )
                                    );
                                }
                            }
                        }
        );


        colunaPreco.setPrefWidth(130);


        // --------------------------------------------------
        // UNIDADE
        // --------------------------------------------------

        TableColumn<Produto, String> colunaUnidade =
                new TableColumn<>("Unidade");


        colunaUnidade.setCellValueFactory(
                new PropertyValueFactory<>("unidade")
        );


        colunaUnidade.setPrefWidth(100);


        // --------------------------------------------------
        // ADICIONAR COLUNAS
        // --------------------------------------------------

        tabela.getColumns()
                .addAll(
                        colunaId,
                        colunaNome,
                        colunaCategoria,
                        colunaPreco,
                        colunaUnidade
                );


        tabela.setItems(
                produtos
        );


        tabela.getStyleClass()
                .add("tabela");


        tabela.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );
    }


    // ==================================================
    // APLICAR FILTROS
    // ==================================================

    private void aplicarFiltros() {

        String texto =
                campoPesquisa.getText();


        Categoria categoria =
                comboCategoria.getValue();


        int categoriaId = 0;


        if (categoria != null) {

            categoriaId =
                    categoria.getId();
        }


        produtos.clear();


        produtos.addAll(
                produtoDAO.filtrar(
                        texto,
                        categoriaId
                )
        );
    }


    // ==================================================
    // ALERTA
    // ==================================================

    private void mostrarAlerta(
            Alert.AlertType tipo,
            String mensagem
    ) {

        Alert alerta =
                new Alert(tipo);


        alerta.setTitle(
                "Sistema de Preços"
        );


        alerta.setHeaderText(
                null
        );


        alerta.setContentText(
                mensagem
        );


        alerta.showAndWait();
    }
}
