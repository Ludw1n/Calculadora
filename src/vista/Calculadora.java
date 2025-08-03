package vista;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.DecimalFormat;

public class Calculadora extends JFrame implements ActionListener, KeyListener {
    JTextField display;
    boolean nuevaOperacion = true;
    boolean error = false;
    File bitacora = new File("bitacoraCalculadora.txt");

    public Calculadora() {
        setTitle("Calculadora JAVA");
        setSize(350, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        display = new JTextField("0");
        display.setEditable(false);
        display.setFont(new Font("Arial", Font.BOLD, 28));
        display.setHorizontalAlignment(SwingConstants.RIGHT);
        display.setBackground(Color.DARK_GRAY);
        display.setForeground(Color.WHITE);
        add(display, BorderLayout.NORTH);

        JPanel panelBotones = new JPanel(new GridLayout(4, 4, 5, 5));
        String[] botones = {
            "7", "8", "9", "/",
            "4", "5", "6", "*",
            "1", "2", "3", "-",
            "0", ".", "=", "+"
        };
        for (String texto : botones) {
            JButton btn = new JButton(texto);
            btn.setFont(new Font("Arial", Font.BOLD, 20));
            btn.setBackground(new Color(60, 63, 65)); // gris oscuro
            btn.setForeground(Color.WHITE);
            btn.addActionListener(this);
            panelBotones.add(btn);
        }

        panelBotones.setBackground(new Color(43, 43, 43));
        add(panelBotones, BorderLayout.CENTER);
        crearMenu();

        display.addKeyListener(this);
        setVisible(true);
    }

    private void crearMenu() {
        JMenuBar menuBar = new JMenuBar();

        JMenu menuOpciones = new JMenu("Opciones");
        JMenuItem nuevo = new JMenuItem("Nuevo");
        nuevo.addActionListener(e -> reiniciarCalculadora());

        JMenuItem historial = new JMenuItem("Historial");
        historial.addActionListener(e -> mostrarHistorial());

        menuOpciones.add(nuevo);
        menuOpciones.add(historial);

        JMenu menuAyuda = new JMenu("Ayuda");
        JMenuItem ayuda = new JMenuItem("Manual de Usuario");
        ayuda.addActionListener((ActionEvent e) -> {
            JOptionPane.showMessageDialog(Calculadora.this, """
                Manual de Usuario:
                - Utiliza los botones o teclado.
                - Presiona '=' para calcular.
                - Usa el menú para ver historial o reiniciar.""");
        });

        menuAyuda.add(ayuda);

        menuBar.add(menuOpciones);
        menuBar.add(menuAyuda);
        setJMenuBar(menuBar);
    }

    private void reiniciarCalculadora() {
        display.setText("0");
        nuevaOperacion = true;
        error = false;
        guardarEnBitacora("Nuevo");
    }

    private void mostrarHistorial() {
        JTextArea area = new JTextArea(20, 30);
        area.setEditable(false);
        try (BufferedReader br = new BufferedReader(new FileReader(bitacora))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                area.append(linea + "\n");
            }
        } catch (IOException ex) {
            area.setText("No hay historial disponible.");
        }
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Historial de Operaciones", JOptionPane.INFORMATION_MESSAGE);
    }

    private void guardarEnBitacora(String texto) {
        try (FileWriter fw = new FileWriter(bitacora, true)) {
            fw.write(texto + "\n");
        } catch (IOException e) {
            System.err.println("Error al guardar en bitácora.");
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (error) return;

        String cmd = e.getActionCommand();
        Toolkit.getDefaultToolkit().beep();

        if (cmd.matches("[0-9]") || cmd.equals(".")) {
            if (nuevaOperacion || display.getText().equals("0")) {
                display.setText(cmd);
                nuevaOperacion = false;
            } else {
                display.setText(display.getText() + cmd);
            }
        } else if (cmd.matches("[\\+\\-\\*/]")) {
            String textoActual = display.getText();
            if (textoActual.matches(".*[\\+\\-\\*/]$")) {
                display.setText(textoActual.substring(0, textoActual.length() - 1) + cmd);
            } else {
                display.setText(textoActual + cmd);
            }
            nuevaOperacion = false;
        } else if (cmd.equals("=")) {
            String expr = display.getText();
            String operador = "";
            int pos = -1;

            for (int i = 0; i < expr.length(); i++) {
                char ch = expr.charAt(i);
                if ("+-*/".indexOf(ch) >= 0) {
                    operador = String.valueOf(ch);
                    pos = i;
                    break;
                }
            }

            if (operador.isEmpty() || pos == -1) {
                mostrarError("Syntax Error");
                return;
            }

            try {
                double op1 = Double.parseDouble(expr.substring(0, pos));
                double op2 = Double.parseDouble(expr.substring(pos + 1));
                double res = switch (operador) {
                    case "+" -> op1 + op2;
                    case "-" -> op1 - op2;
                    case "*" -> op1 * op2;
                    case "/" -> {
                        if (op2 == 0) {
                            mostrarError("Math Error");
                            yield 0;
                        }
                        yield op1 / op2;
                    }
                    default -> 0;
                };

                display.setText(format(res));
                guardarEnBitacora(expr + " = " + format(res));
                nuevaOperacion = true;
            } catch (NumberFormatException ex) {
                mostrarError("Syntax Error");
            }
        }
    }

    private void mostrarError(String mensaje) {
        display.setText(mensaje);
        nuevaOperacion = true;
        error = true;
        guardarEnBitacora(mensaje);
    }

    private String format(double num) {
        DecimalFormat df = new DecimalFormat("0.######");
        return df.format(num);
    }

    @Override public void keyTyped(KeyEvent e) {}
    @Override public void keyPressed(KeyEvent e) {}
    @Override public void keyReleased(KeyEvent e) {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Calculadora());
    }
}
