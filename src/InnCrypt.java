import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Contém toda a lógica para o algoritmo de cifra de blocos InnCrypt.
 * Opera em blocos de 32 bits com uma chave de 32 bits.
 * Implementa uma rede de substituição-permutação de 3 rodadas.
 * NÃO utiliza bibliotecas de criptografia externas.
 */
public class InnCrypt {

    private static final int NUM_ROUNDS = 3;
    private final int[] subkeys;
    private final int[][] sBoxes;
    private final int[][] inverseSBoxes;
    private final int[][] pBoxes;
    private final int[][] inversePBoxes;

    /**
     * Construtor da classe InnCrypt.
     * Prepara todas as subchaves, S-Boxes e P-Boxes necessárias para criptografia e descriptografia.
     *
     * @param mainKey A chave principal de 32 bits (representada como um int).
     */
    public InnCrypt(int mainKey) {
        this.subkeys = generateSubkeys(mainKey);

        this.sBoxes = new int[NUM_ROUNDS][256];
        this.inverseSBoxes = new int[NUM_ROUNDS][256];
        this.pBoxes = new int[NUM_ROUNDS][32];
        this.inversePBoxes = new int[NUM_ROUNDS][32];

        for (int i = 0; i < NUM_ROUNDS; i++) {
            generateSBox(subkeys[i], i);
            generatePBox(subkeys[i], i);
        }
    }

    /**
     * Gera 3 subchaves a partir da chave principal usando rotações de bits.
     * @param key A chave principal.
     * @return Um array de 3 subchaves int.
     */
    private int[] generateSubkeys(int key) {
        int[] keys = new int[NUM_ROUNDS];
        keys[0] = Integer.rotateLeft(key, 8);
        keys[1] = Integer.rotateLeft(key, 16);
        keys[2] = Integer.rotateLeft(key, 24);
        return keys;
    }

    /**
     * Gera uma S-Box e sua inversa para uma dada rodada, baseada na subchave.
     * A S-Box é uma permutação dos valores de 0-255, embaralhada de forma determinística
     * usando a subchave como semente para o gerador de números aleatórios.
     * @param subkey A subchave da rodada.
     * @param round A rodada atual (para armazenar a S-Box no array).
     */
    private void generateSBox(int subkey, int round) {
        List<Integer> baseList = new ArrayList<>();
        for (int i = 0; i < 256; i++) {
            baseList.add(i);
        }

        // Embaralha a lista de forma determinística usando a subchave como semente
        Collections.shuffle(baseList, new Random(subkey));

        for (int i = 0; i < 256; i++) {
            sBoxes[round][i] = baseList.get(i);
            // Cria a S-Box inversa
            inverseSBoxes[round][sBoxes[round][i]] = i;
        }
    }

    /**
     * Gera uma P-Box e sua inversa para uma dada rodada, baseada na subchave.
     * A P-Box define como os 32 bits de um bloco são permutados.
     * Também usa Random com a subchave como semente para ser dependente da chave.
     * @param subkey A subchave da rodada.
     * @param round A rodada atual.
     */
    private void generatePBox(int subkey, int round) {
        List<Integer> baseList = new ArrayList<>();
        for (int i = 0; i < 32; i++) {
            baseList.add(i);
        }

        Collections.shuffle(baseList, new Random(subkey ^ 0xAAAAAAAA)); // XOR para diferenciar a semente da S-Box

        for (int i = 0; i < 32; i++) {
            pBoxes[round][i] = baseList.get(i);
            // Cria a P-Box inversa
            inversePBoxes[round][pBoxes[round][i]] = i;
        }
    }

    /**
     * Aplica a camada de substituição da S-Box em um bloco de 32 bits.
     * @param block O bloco a ser substituído.
     * @param sbox A S-Box a ser usada.
     * @return O bloco após a substituição.
     */
    private int substitute(int block, int[] sbox) {
        int result = 0;
        for (int i = 0; i < 4; i++) {
            // Extrai o i-ésimo byte
            int byteValue = (block >> (i * 8)) & 0xFF;
            // Substitui usando a S-Box
            int substitutedByte = sbox[byteValue];
            // Coloca o byte substituído de volta no resultado
            result |= substitutedByte << (i * 8);
        }
        return result;
    }

    /**
     * Aplica a camada de permutação da P-Box em um bloco de 32 bits.
     * @param block O bloco a ser permutado.
     * @param pbox A P-Box a ser usada.
     * @return O bloco após a permutação.
     */
    private int permute(int block, int[] pbox) {
        int result = 0;
        for (int i = 0; i < 32; i++) {
            // Pega o i-ésimo bit do bloco original
            int bit = (block >> i) & 1;
            // Move o bit para a nova posição definida pela P-Box
            result |= bit << pbox[i];
        }
        return result;
    }

    /**
     * Criptografa um único bloco de 32 bits.
     * @param block O bloco de texto claro.
     * @return O bloco de texto cifrado.
     */
    public int encryptBlock(int block) {
        int currentBlock = block;
        // 3 rodadas de criptografia
        for (int i = 0; i < NUM_ROUNDS; i++) {
            currentBlock ^= subkeys[i]; // 1. XOR com a subchave
            currentBlock = substitute(currentBlock, sBoxes[i]); // 2. Substituição
            currentBlock = permute(currentBlock, pBoxes[i]); // 3. Permutação
        }
        return currentBlock;
    }

    /**
     * Descriptografa um único bloco de 32 bits.
     * As operações e as chaves são usadas na ordem inversa.
     * @param block O bloco de texto cifrado.
     * @return O bloco de texto claro.
     */
    public int decryptBlock(int block) {
        int currentBlock = block;
        // 3 rodadas de descriptografia (em ordem reversa)
        for (int i = NUM_ROUNDS - 1; i >= 0; i--) {
            currentBlock = permute(currentBlock, inversePBoxes[i]); // 1. Permutação Inversa
            currentBlock = substitute(currentBlock, inverseSBoxes[i]); // 2. Substituição Inversa
            currentBlock ^= subkeys[i]; // 3. XOR com a subchave
        }
        return currentBlock;
    }
}