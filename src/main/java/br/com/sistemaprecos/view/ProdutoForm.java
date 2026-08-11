package br.com.sistemaprecos.view;

import br.com.sistemaprecos.dao.CategoriaDAO;
import br.com.sistemaprecos.dao.ProdutoDAO;
import br.com.sistemaprecos.model.Categoria;
import br.com.sistemaprecos.model.Produto;

import javafx.collections.FXCollections;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class ProdutoForm {

    public static void abrir(Produto produtoExistente) {

        Stage janela = new Stage();

        janela.setTitle(
                produtoExistente == null
                        ? "Adicionar Produto"
                        : "Editar Produto"
        );

        janela.initModality(
                Modality.APPLICATION_MODAL
        );

        Label labelNome = new Label("Nome:");

        TextField campoNome = new TextField();

        Label labelPreco = new Label("Preço:");

        TextField campoPreco = new TextField();

        Label labelUnidade = new Label("Unidade:");

        ComboBox<String> comboUnidade =
                new ComboBox<>();

        comboUnidade.setItems(
                FXCollections.observableArrayList(
                        "UN",
                        "KG",
                        "L",
                        "CX",
                        "PACOTE"
                )
        );

        Label labelCategoria =
                new Label("Categoria:");

        ComboBox<Categoria> comboCategoria =
                new ComboBox<>();

       CategoriaDAO categoriaDAO =
        new CategoriaDAO();

var categorias = categoriaDAO.listar();

System.out.println(
        "Categorias encontradas: " + categorias.size()
);

comboCategoria.setItems(
        FXCollections.observableArrayList(categorias)
);

        /*
         * Se estamos editando,
         * preencher os campos.
         */

        if (produtoExistente != null) {

            campoNome.setText(
                    produtoExistente.getNome()
            );

            campoPreco.setText(
                    String.valueOf(
                            produtoExistente.getPreco()
                    )
            );

            comboUnidade.setValue(
                    produtoExistente.getUnidade()
            );

            for (Categoria categoria :
                    comboCategoria.getItems()) {

                if (categoria.getId()
                        == produtoExistente.getCategoriaId()) {

                    comboCategoria.setValue(
                            categoria
                    );

                    break;
                }
            }

        } else {

            comboUnidade.setValue("UN");
        }

        Button botaoSalvar =
                new Button("Salvar");

        Button botaoCancelar =
                new Button("Cancelar");

        botaoCancelar.setOnAction(
                event -> janela.close()
        );

        botaoSalvar.setOnAction(event -> {

            String nome =
                    campoNome.getText();

            String precoTexto =
                    campoPreco.getText();

            if (nome.isBlank()
                    || precoTexto.isBlank()) {

                mostrarAlerta(
                        Alert.AlertType.WARNING,
                        "Preencha o nome e o preço."
                );

                return;
            }

            try {

                double preco =
                        Double.parseDouble(
                                precoTexto.replace(
                                        ",",
                                        "."
                                )
                        );

                Categoria categoria =
                        comboCategoria.getValue();

                if (categoria == null) {

                    mostrarAlerta(
                            Alert.AlertType.WARNING,
                            "Selecione uma categoria."
                    );

                    return;
                }

                ProdutoDAO produtoDAO =
                        new ProdutoDAO();

                if (produtoExistente == null) {

                    Produto novoProduto =
                            new Produto(
                                    nome,
                                    preco,
                                    comboUnidade.getValue(),
                                    categoria.getId()
                            );

                    produtoDAO.adicionar(
                            novoProduto
                    );

                } else {

                    produtoExistente.setNome(nome);

                    produtoExistente.setPreco(
                            preco
                    );

                    produtoExistente.setUnidade(
                            comboUnidade.getValue()
                    );

                    produtoExistente.setCategoriaId(
                            categoria.getId()
                    );

                    produtoDAO.editar(
                            produtoExistente
                    );
                }

                janela.close();

            } catch (NumberFormatException e) {

                mostrarAlerta(
                        Alert.AlertType.ERROR,
                        "Digite um preço válido."
                );
            }
        });

        GridPane layout =
                new GridPane();

        layout.setHgap(10);
        layout.setVgap(10);

        layout.setStyle(
                "-fx-padding: 20px;"
        );

        layout.add(
                labelNome,
                0,
                0
        );

        layout.add(
                campoNome,
                1,
                0
        );

        layout.add(
                labelPreco,
                0,
                1
        );

        layout.add(
                campoPreco,
                1,
                1
        );

        layout.add(
                labelUnidade,
                0,
                2
        );

        layout.add(
                comboUnidade,
                1,
                2
        );

        layout.add(
                labelCategoria,
                0,
                3
        );

        layout.add(
                comboCategoria,
                1,
                3
        );

        layout.add(
                botaoCancelar,
                0,
                4
        );

        layout.add(
                botaoSalvar,
                1,
                4
        );

        Scene cena =
                new Scene(
                        layout,
                        400,
                        300
                );

        janela.setScene(cena);

        janela.showAndWait();
    }

    private static void mostrarAlerta(
            Alert.AlertType tipo,
            String mensagem) {

        Alert alerta =
                new Alert(tipo);

        alerta.setTitle("Atenção");

        alerta.setHeaderText(null);

        alerta.setContentText(
                mensagem
        );

        alerta.showAndWait();
    }
}