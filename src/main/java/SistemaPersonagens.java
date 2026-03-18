import java.sql.*;
import java.util.Scanner;


public class SistemaPersonagens {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        PersonagemDAO dao = new PersonagemDAO();

        System.out.println("--- BEM-VINDO AO CRIADOR DE PERSONAGENS ---");

        int opcao = 0;

        while (opcao!= 5) {
            System.out.println("\n 1 - Adicionar um personagem");
            System.out.println("2 - Listar personagens");
            System.out.println("3 - Remover personagem");
            System.out.println("4 - Editar");
            System.out.println("5 - Sair");

            System.out.print("Escolha uma opcao: ");
            opcao = scanner.nextInt(); // esse aqui pega a opcao que o usuario colocou
            scanner.nextLine(); // esse aqui limpa o enter

            if (opcao == 1){
                System.out.print("Nome do personagem: ");
                String nome = scanner.nextLine();

                System.out.print("Classe ( mago, heroi, vilao, etc ): ");
                String classe = scanner.nextLine();

                System.out.print("Nivel inicial: ");
                int nivel = scanner.nextInt(); // MUDAR DE String PARA int
                scanner.nextLine(); // LIMPAR O ENTER

                Personagem p = new Personagem(nome, classe, nivel);
                dao.salvar(p);
            }

            else if (opcao == 2){
                dao.listarTodos();
            }

            else if (opcao == 3) {
                System.out.print("ID do personagem pra remover: ");

                if (scanner.hasNextInt()) {
                    int id = scanner.nextInt();
                    scanner.nextLine();

                    dao.remover(id);
                } else {
                    System.out.println("Digite um id valido!");
                    scanner.nextLine();
                }
            }

            else if (opcao == 4) {
                System.out.print("ID do personagem para editar: ");

                if (scanner.hasNextInt()) {
                    int id = scanner.nextInt();
                    scanner.nextLine();

                    System.out.print("Novo nome: ");
                    String nome = scanner.nextLine();

                    System.out.print("Nova classe: ");
                    String classe = scanner.nextLine();

                    System.out.println("Novo nivel: ");
                    int nivel = scanner.nextInt();
                    scanner.nextLine();

                    dao.editar(id, nome, classe, nivel);

                } else {
                    System.out.println(" ID invalido!");
                    scanner.nextLine();
                }
            }

            else if (opcao == 5){
                System.out.println("Saindo....");
            }
            else {
                System.out.println("Opcao invalida!!");
            }

        }

        scanner.close();
    }
}

class Personagem {
    private int id;
    private String nome;
    private String classe;
    private int nivel;

    public Personagem(String nome, String classe, int nivel) { // cria o objeto
        this.nome = nome;
        this.classe = classe;
        this.nivel = nivel;
    }

    // Getters (O DAO usa para ler o objeto e gravar no SQL)
    public String getNome() { return nome; }
    public String getClasse() { return classe; }
    public int getNivel() { return nivel; }
}

// 3. O DAO (Onde o JDBC acontece de verdade)
class PersonagemDAO {
    public void salvar(Personagem p) {
        String sql = "INSERT INTO personagens (nome, classe, nivel) VALUES (?, ?, ?)";
        try (Connection con = MinhaConexao.get();
             PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, p.getNome());
            pstmt.setString(2, p.getClasse());
            pstmt.setInt(3, p.getNivel());
            pstmt.executeUpdate();
            System.out.println("\n [DAO] Personagem enviado para o banco com sucesso!");
        } catch (SQLException e) {
            System.err.println(" Erro ao salvar personagem: " + e.getMessage());
        }
    }

    public void listarTodos() {
        String sql = "SELECT * FROM Personagens";
        try (Connection con = MinhaConexao.get();
             Statement stmt = con.createStatement();

             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.println("\n--- PERSONAGENS CADASTRADOS ---");
            while (rs.next()) {
                System.out.println(
                        "ID: " + rs.getInt("id") +
                                " | Nome: " + rs.getString("nome") +
                                " (Classe: " + rs.getString("classe") +
                                " (Nivel: " + rs.getInt("nivel") + ")"                );
            };
        } catch (SQLException e) {
            System.err.println(" Erro ao listar personagens: " + e.getMessage());
        }
    }

    public void remover(int id) {
        String sql = "DELETE FROM Personagens WHERE id = ?";

        try (Connection con = MinhaConexao.get();
             PreparedStatement pstmt = con.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();

            System.out.println("Personagem removido!");

        } catch (SQLException e) {
            System.err.println("Erro ao remover personagem: " + e.getMessage());
        }
    }

    public void editar(int id, String nome, String classe, int nivel) {
        String sql = "UPDATE personagens SET nome = ?, classe = ?, nivel = ? WHERE id = ?";

        try (Connection con = MinhaConexao.get();
             PreparedStatement pstmt = con.prepareStatement(sql)) {

            pstmt.setString(1, nome);
            pstmt.setString(2, classe);
            pstmt.setInt(3, nivel);
            pstmt.setInt(4, id);

            int linhas = pstmt.executeUpdate();

            if (linhas > 0) {
                System.out.println("Personagem atualizado!");
            } else {
                System.out.println("ID não encontrado.");
            }

        } catch (SQLException e) {
            System.out.println("Erro ao editar: " + e.getMessage());
        }
    }
}
// 4. A FACTORY (A chave de entrada do 1banco)
class MinhaConexao {    public static Connection get() throws SQLException {
        try {
            // Isso aqui força o carregamento do driver que você acabou de por no pom.xml
            Class.forName("org.h2.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Driver não encontrado! Verifique o pom.xml");
        }

        String url = "jdbc:h2:file:C:/Users/avicente/IdeaProjects/Joguinho/loja;AUTO_SERVER=TRUE;DB_CLOSE_DELAY=-1";
        return DriverManager.getConnection(url, "sa", "");
    }
}