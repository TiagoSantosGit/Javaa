package Thread;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.Timer;

public class TelaTime extends JDialog {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private JPanel jPanel = new JPanel(new GridBagLayout());
    private JLabel descricaoHora = new JLabel("Time Thread 1");
    private JLabel descricaoHora2 = new JLabel("Time Thread 2");
    private JTextField mostraTempo = new JTextField();
    private JTextField mostraTempo2 = new JTextField();
    private JButton jButton = new JButton("Start");
    private JButton jButton2 = new JButton("Stop");

    private static final DateTimeFormatter FORMATO_RAPIDO = DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm:ss.SSS.XXX");
    private static final DateTimeFormatter FORMATO_SEGUNDOS = DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm.ss");
    private final Timer relogio = new Timer(10, _ -> mostraTempo.setText(ZonedDateTime.now().format(FORMATO_RAPIDO)));
    private final Timer relogio2 = new Timer(1000, _ -> mostraTempo2.setText(ZonedDateTime.now().format(FORMATO_SEGUNDOS)));

    public TelaTime() {
        setTitle("Minha tela de thread");
        setSize(new Dimension(600, 300));
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        relogio.setInitialDelay(0);
        relogio2.setInitialDelay(0);
        jButton2.setEnabled(false);


        // controlador de posicionamento de componentes
        GridBagConstraints gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.insets = new Insets(5, 10, 5, 5); // espacamentos
        gridBagConstraints.anchor = GridBagConstraints.WEST;

        descricaoHora.setPreferredSize(new Dimension(200, 25));
        gridBagConstraints.gridy++;
        jPanel.add(descricaoHora, gridBagConstraints);

        mostraTempo.setPreferredSize(new Dimension(200, 25));
        gridBagConstraints.gridy++;
        mostraTempo.setEditable(false);
        jPanel.add(mostraTempo, gridBagConstraints);

        descricaoHora2.setPreferredSize(new Dimension(200, 25));
        gridBagConstraints.gridy++;
        jPanel.add(descricaoHora2, gridBagConstraints);

        mostraTempo2.setPreferredSize(new Dimension(200, 25));
        gridBagConstraints.gridy++;
        mostraTempo2.setEditable(false);
        jPanel.add(mostraTempo2, gridBagConstraints);

        gridBagConstraints.gridwidth = 1;

        jButton.setPreferredSize(new Dimension(92, 25));
        gridBagConstraints.gridy++;
        jPanel.add(jButton, gridBagConstraints);

        jButton2.setPreferredSize(new Dimension(92, 25));
        gridBagConstraints.gridx++;
        jPanel.add(jButton2, gridBagConstraints);

        jButton.addActionListener(_ -> {
            relogio2.start();
            jButton.setEnabled(false);
            jButton2.setEnabled(true);
        });
        jButton2.addActionListener(_ -> {
            relogio2.stop();
            jButton.setEnabled(true);
            jButton2.setEnabled(false);
        });

        relogio.start();
        add(jPanel, BorderLayout.WEST);
        setVisible(true);// tela visivel na tela, sempre o ultimo comando
    }

    @Override
    public void dispose() {
        relogio.stop();
        relogio2.stop();
        super.dispose();
    }
}
