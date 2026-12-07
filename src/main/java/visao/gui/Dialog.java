package visao.gui;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.JOptionPane;

// Funções para mostrar mensagens e ler dados usando JOptionPane
public class Dialog{

    public static int menu(String titulo, String texto) {
        String opcao = JOptionPane.showInputDialog(null, texto, titulo, JOptionPane.QUESTION_MESSAGE);
        if (opcao == null) {
            return 0; 
        }
        try {
            return Integer.parseInt(opcao);
        } catch (Exception e) {
            return -1;
        }
    }

    public static String lerTexto(String mensagem) {
        return JOptionPane.showInputDialog(mensagem);
    }

    public static Integer lerInt(String mensagem) {
        String texto = lerTexto(mensagem);
        if (texto == null) {
            return null;
        }
        try {
            return Integer.parseInt(texto);
        } catch (Exception e) {
            erro("Número inválido!");
            return lerInt(mensagem);
        }
    }

    public static Double lerDouble(String mensagem) {
        String texto = lerTexto(mensagem);
        if (texto == null) {
            return null;
        }
        try {
            return Double.parseDouble(texto.replace(",", "."));
        } catch (Exception e) {
            erro("Valor inválido!");
            return lerDouble(mensagem);
        }
    }

    public static LocalDate lerData(String mensagem) {
        String texto = lerTexto(mensagem + " (dd/MM/yyyy)");
        if (texto == null) {
            return null;
        }
        try {
            return LocalDate.parse(texto, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        } catch (Exception e) {
            erro("Data inválida!");
            return lerData(mensagem);
        }
    }

    public static void info(String mensagem) {
        JOptionPane.showMessageDialog(null, mensagem);
    }

    public static void erro(String mensagem) {
        JOptionPane.showMessageDialog(null, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    public static void lista(String titulo, List<?> itens) {
        if (itens.isEmpty()) {
            info("Nenhum registro encontrado.");
            return;
        }
        String texto = "";
        for (Object item : itens) {
            texto += item + "\n";
        }
        JOptionPane.showMessageDialog(null, texto, titulo, JOptionPane.PLAIN_MESSAGE);
    }
}
