# Sistema de Preços

Sistema desktop desenvolvido em **Java**, utilizando **JavaFX** para a interface gráfica e **Maven** para gerenciamento do projeto.

## Tecnologias utilizadas

* Java
* JavaFX
* Maven
* SQLite
* JDBC
* CSS
* Git/GitHub

## Pré-requisitos

Antes de executar o projeto, é necessário instalar:

### 1. Java JDK

Instale o **JDK 21** ou uma versão compatível com o projeto.

Depois da instalação, verifique:

```bash
java -version
```

E:

```bash
javac -version
```

### 2. Maven

Instale o Apache Maven.

Verifique a instalação:

```bash
mvn -version
```

## Baixando o projeto

Clone o repositório:

```bash
git clone https://github.com/srlv/Sistema-de-Pre-os.git
```

Entre na pasta do projeto:

```bash
cd Sistema-de-Pre-os
```

## Instalando as dependências

O projeto utiliza Maven para baixar automaticamente as dependências.

Execute:

```bash
mvn clean install
```

Caso queira apenas compilar:

```bash
mvn clean compile
```

## Executando o projeto

Para executar o projeto com Maven:

```bash
mvn javafx:run
```

O sistema deverá abrir automaticamente a janela do **Sistema de Preços**.

## Banco de dados

O sistema utiliza **SQLite**.

O banco de dados é utilizado para armazenar:

* Produtos
* Categorias
* Preços
* Unidades dos produtos

Caso o projeto utilize um arquivo `.db`, ele deve estar no local esperado pela classe `Database`.

## Estrutura do projeto

```text
sistema-precos/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── br/
│       │       └── com/
│       │           └── sistemaprecos/
│       │               ├── dao/
│       │               ├── database/
│       │               ├── model/
│       │               └── view/
│       │
│       └── resources/
│           └── style.css
│
├── pom.xml
├── .gitignore
└── README.md
```

## Funcionalidades

* Cadastro de produtos
* Edição de produtos
* Exclusão de produtos
* Cadastro de categorias
* Pesquisa de produtos
* Filtro de produtos por categoria
* Exibição de preços
* Definição de unidade do produto
* Interface gráfica com JavaFX

## Comandos principais

### Clonar

```bash
git clone https://github.com/srlv/Sistema-de-Pre-os.git
```

### Entrar na pasta

```bash
cd Sistema-de-Pre-os
```

### Compilar

```bash
mvn clean compile
```

### Instalar dependências e gerar o projeto

```bash
mvn clean install
```

### Executar

```bash
mvn javafx:run
```
