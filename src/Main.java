import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;

/**
 * Classe principal para executar a criptografia e descriptografia de arquivos.
 * Lida com a interface do usuário, leitura/escrita de arquivos e padding.
 */
public class Main {

    private static final int BLOCK_SIZE = 4; // 4 bytes = 32 bits

    public static void main(String[] args) {
        if (args.length != 4) {
            System.out.println("Uso: java Main <encrypt|decrypt> <arquivo_entrada> <arquivo_saida> <chave_numerica>");
            System.out.println("Exemplo: java Main encrypt contrato.txt contrato.enc 123456789");
            return;
        }

        String mode = args[0];
        Path inputFile = Paths.get(args[1]);
        Path outputFile = Paths.get(args[2]);
        int key;

        try {
            key = Integer.parseInt(args[3]);
        } catch (NumberFormatException e) {
            System.err.println("Erro: A chave deve ser um número inteiro de 32 bits.");
            return;
        }

        try {
            InnCrypt cipher = new InnCrypt(key);
            byte[] inputBytes = Files.readAllBytes(inputFile);

            if ("encrypt".equalsIgnoreCase(mode)) {
                byte[] encryptedBytes = processFile(cipher, inputBytes, true);
                Files.write(outputFile, encryptedBytes);
                System.out.println("Arquivo criptografado com sucesso em: " + outputFile);
            } else if ("decrypt".equalsIgnoreCase(mode)) {
                byte[] decryptedBytes = processFile(cipher, inputBytes, false);
                Files.write(outputFile, decryptedBytes);
                System.out.println("Arquivo descriptografado com sucesso em: " + outputFile);
            } else {
                System.err.println("Erro: Modo inválido. Use 'encrypt' ou 'decrypt'.");
            }

        } catch (IOException e) {
            System.err.println("Erro ao processar o arquivo: " + e.getMessage());
        }
    }

    /**
     * Processa os bytes do arquivo (criptografando ou descriptografando).
     * @param cipher A instância do InnCrypt com a chave carregada.
     * @param data Os dados do arquivo.
     * @param isEncrypt true para criptografar, false para descriptografar.
     * @return Os dados processados.
     */
    private static byte[] processFile(InnCrypt cipher, byte[] data, boolean isEncrypt) {
        byte[] processedData;

        if (isEncrypt) {
            data = addPadding(data);
        }

        // Buffer para os dados de saída
        ByteBuffer outputBuffer = ByteBuffer.allocate(data.length);

        // Processa o arquivo em blocos de 4 bytes
        for (int i = 0; i < data.length; i += BLOCK_SIZE) {
            // Converte 4 bytes para um int (bloco de 32 bits)
            int block = ByteBuffer.wrap(data, i, BLOCK_SIZE).getInt();
            int resultBlock;

            if (isEncrypt) {
                resultBlock = cipher.encryptBlock(block);
            } else {
                resultBlock = cipher.decryptBlock(block);
            }

            outputBuffer.putInt(resultBlock);
        }

        processedData = outputBuffer.array();

        if (!isEncrypt) {
            processedData = removePadding(processedData);
        }

        return processedData;
    }

    /**
     * Adiciona padding PKCS#7 aos dados para garantir que o tamanho seja múltiplo do tamanho do bloco.
     * @param data Dados originais.
     * @return Dados com padding.
     */
    private static byte[] addPadding(byte[] data) {
        int paddingSize = BLOCK_SIZE - (data.length % BLOCK_SIZE);
        // Se já for múltiplo, adiciona um bloco inteiro de padding
        if (paddingSize == 0) {
            paddingSize = BLOCK_SIZE;
        }

        byte[] paddedData = new byte[data.length + paddingSize];
        System.arraycopy(data, 0, paddedData, 0, data.length);

        for (int i = data.length; i < paddedData.length; i++) {
            paddedData[i] = (byte) paddingSize;
        }

        return paddedData;
    }

    /**
     * Remove o padding PKCS#7 dos dados descriptografados.
     * @param data Dados com padding.
     * @return Dados originais sem padding.
     */
    private static byte[] removePadding(byte[] data) {
        if (data.length == 0) {
            return data;
        }

        int paddingSize = data[data.length - 1];

        // Validação básica do padding
        if (paddingSize < 1 || paddingSize > BLOCK_SIZE) {
            return data; // Padding inválido, retorna os dados como estão
        }

        return Arrays.copyOfRange(data, 0, data.length - paddingSize);
    }
}