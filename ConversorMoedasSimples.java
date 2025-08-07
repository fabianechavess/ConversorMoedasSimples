import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;
import com.google.gson.Gson;

public class ConversorMoedasSimples {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        String[] moedas = {"USD", "BRL", "EUR", "GBP", "JPY"};

        System.out.println("Conversor de Moedas Simples");
        System.out.println("Moedas disponíveis:");

        for (int i = 0; i < moedas.length; i++) {
            System.out.println((i + 1) + ". " + moedas[i]);
        }

        try {
            System.out.print("Digite o número da moeda de origem: ");
            int origem = scanner.nextInt() - 1;

            System.out.print("Digite o número da moeda de destino: ");
            int destino = scanner.nextInt() - 1;

            System.out.print("Digite o valor para conversão: ");
            double valor = scanner.nextDouble();

            double taxa = getTaxaConversao(moedas[origem], moedas[destino]);
            double resultado = valor * taxa;

            System.out.printf("\n%.2f %s = %.2f %s\n", valor, moedas[origem], resultado, moedas[destino]);

        } catch (Exception e) {
            System.out.println("Ocorreu um erro: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }

    public static double getTaxaConversao(String de, String para) throws Exception {
        String apiKey = "b1cb47a0b20029627e1a8bf5";
        String endereco = "https://v6.exchangerate-api.com/v6/" + apiKey + "/pair/" + de + "/" + para;

        URL url = new URL(endereco);
        HttpURLConnection conexao = (HttpURLConnection) url.openConnection();
        conexao.setRequestMethod("GET");

        BufferedReader leitor = new BufferedReader(
                new InputStreamReader(conexao.getInputStream()));

        StringBuilder resposta = new StringBuilder();
        String linha;

        while ((linha = leitor.readLine()) != null) {
            resposta.append(linha);
        }

        leitor.close();

        Gson gson = new Gson();
        RespostaAPI dados = gson.fromJson(resposta.toString(), RespostaAPI.class);

        if (!"success".equals(dados.result)) {
            throw new RuntimeException("Erro na API: " + resposta.toString());
        }

        return dados.conversion_rate;
    }
}

class RespostaAPI {
    String result;
    double conversion_rate;
}
