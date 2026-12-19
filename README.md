# MChat

Um chatbot de inteligência artificial executado diretamente no terminal, utilizando **Java** e **Ollama**.

## 📦 Instalação

### 1. Pré-requisitos

Antes de instalar o MChat, você precisa ter:

- **Java 17 ou superior** instalado.
- **Ollama** instalado no computador.
- Um modelo de IA baixado no Ollama.

### 2. Baixe o MChat

1. Acesse a seção [Releases](../../releases) deste repositório.
2. Baixe o arquivo `mchat.zip` da versão desejada.
3. Extraia o conteúdo do ZIP.

A estrutura dos arquivos será:

```text
mchat/
├── mchat.jar
└── mchat.bat
```

### 3. Instale

Mova a pasta `mchat` para a unidade `C:\`.

O resultado deve ser:

```text
C:\mchat\
├── mchat.jar
└── mchat.bat
```

### 4. Configure o Ollama

Caso ainda não tenha baixado o modelo padrão, abra o terminal e execute:

```bash
ollama pull llama3.2
```

Você também pode utilizar outro modelo compatível com o Ollama, desde que configure o nome correspondente ao iniciar a aplicação.

### 5. Execute

Entre na pasta `C:\mchat` e execute:

```text
mchat.bat
```

Pronto! O MChat estará disponível no terminal.

---

## ⌨️ Comandos disponíveis

| Comando | Descrição |
|---|---|
| `/clear` | Limpa a tela do terminal. |
| `/clear-history` | Limpa o histórico da conversa. |
| `/exit` | Encerra a aplicação. |

## 🛠️ Tecnologias utilizadas

- Java
- Maven
- JLine
- Jackson
- Ollama

## ⚠️ Observações

- O Java e o Ollama não estão incluídos no arquivo ZIP.
- O modelo de IA precisa ser baixado separadamente.
- É necessário que o Ollama esteja acessível em `http://localhost:11434`.
- O MChat funciona localmente, utilizando os recursos do computador.

## 📥 Downloads

Confira as versões disponíveis na seção [Releases](../../releases) do GitHub.

---

Desenvolvido para proporcionar uma experiência simples de interação com modelos de inteligência artificial diretamente no terminal.
