package main;

import dao.AffectationDAO;
import dao.EmployeDAO;
import dao.LieuDAO;
import model.Affectation;
import model.Employe;
import model.Lieu;
import service.AffectationService;
import service.EmployeService;
import service.LieuService;
import util.EmailSender;
import util.PdfGenerator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Random;

public class Main extends JFrame {
    private JTextArea output;
    private EmployeService employeService = new EmployeService();
    private AffectationService affectationService = new AffectationService();
    private LieuService lieuService = new LieuService();
    private EmployeDAO employeDAO = new EmployeDAO();
    private JTabbedPane tabbedPane;

    public Main() {
        // Set up the frame
        setTitle("Application de Gestion");
        setSize(1000, 700); // Slightly larger for better spacing
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(245, 245, 250)); // Soft lavender background

        // Initialize components
        output = new JTextArea();
        output.setEditable(false);
        output.setFont(new Font("Courier New", Font.PLAIN, 14));
        output.setBackground(new Color(255, 255, 255));
        output.setForeground(new Color(30, 30, 30));
        output.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        output.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane outputScrollPane = new JScrollPane(output);
        outputScrollPane.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Create tabbed pane with enhanced styling
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        tabbedPane.setBackground(new Color(255, 255, 255));
        tabbedPane.setForeground(new Color(33, 33, 33));
        tabbedPane.setOpaque(true);
        tabbedPane.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // Panels for buttons with scrollable containers
        JPanel employePanel = new JPanel(new GridLayout(2, 3, 20, 20));
        employePanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        employePanel.setBackground(new Color(245, 245, 250)); // Soft lavender
        JScrollPane employeScrollPane = new JScrollPane(employePanel);
        employeScrollPane.setBorder(null);

        JPanel affectationPanel = new JPanel(new GridLayout(2, 4, 20, 20));
        affectationPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        affectationPanel.setBackground(new Color(245, 245, 250)); // Soft lavender
        JScrollPane affectationScrollPane = new JScrollPane(affectationPanel);
        affectationScrollPane.setBorder(null);

        JPanel lieuPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        lieuPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        lieuPanel.setBackground(new Color(245, 245, 250)); // Soft lavender
        JScrollPane lieuScrollPane = new JScrollPane(lieuPanel);
        lieuScrollPane.setBorder(null);

        JPanel homePanel = new JPanel(new GridLayout(1, 3, 20, 20));
        homePanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        homePanel.setBackground(new Color(245, 245, 250)); // Soft lavender
        JScrollPane homeScrollPane = new JScrollPane(homePanel);
        homeScrollPane.setBorder(null);

        // Employe buttons with icons and tooltips
        JButton btnAfficherEmp = createStyledButton("Afficher Employés", "\uD83D\uDC65", "Afficher la liste de tous les employés");
        JButton btnRechercheEmp = createStyledButton("Rechercher", "\uD83D\uDD0D", "Rechercher un employé par nom ou prénom");
        JButton btnNonAffectes = createStyledButton("Non Affectés", "\uD83D\uDEAB", "Lister les employés non affectés");
        JButton btnCreateEmp = createStyledButton("Créer Employé", "\uD83D\uDC64+", "Ajouter un nouvel employé");
        JButton btnUpdateEmp = createStyledButton("Modifier Employé", "\uD83D\uDD8C", "Modifier les détails d'un employé");
        JButton btnDeleteEmp = createStyledButton("Supprimer Employé", "\uD83D\uDDD1", "Supprimer un employé");

        // Affectation buttons with icons and tooltips
        JButton btnAfficherAffect = createStyledButton("Afficher Affectations", "\uD83D\uDCCB", "Afficher toutes les affectations");
        JButton btnCreateAffect = createStyledButton("Créer Affectation", "\uD83D\uDD16+", "Créer une nouvelle affectation");
        JButton btnUpdateAffect = createStyledButton("Modifier Affectation", "\uD83D\uDD8C", "Modifier une affectation existante");
        JButton btnDeleteAffect = createStyledButton("Supprimer Affectation", "\uD83D\uDDD1", "Supprimer une affectation");
        JButton btnHistoriqueAffect = createStyledButton("Historique", "\uD83D\uDCC4", "Voir l'historique des affectations d'un employé");
        JButton btnAffectDates = createStyledButton("Affectations par Dates", "\uD83D\uDCC5", "Lister les affectations par plage de dates");
        JButton btnGeneratePdf = createStyledButton("Générer PDF", "\uD83D\uDCDD", "Générer un PDF pour une affectation");
        JButton btnNotifyEmail = createStyledButton("Notifier par Email", "\uD83D\uDCE7", "Envoyer une notification par email");

        // Lieu buttons with icons and tooltips
        JButton btnAfficherLieu = createStyledButton("Afficher Lieux", "\uD83D\uDDFA", "Afficher la liste des lieux");
        JButton btnCreateLieu = createStyledButton("Créer Lieu", "\uD83C\uDFD7+", "Ajouter un nouveau lieu");
        JButton btnUpdateLieu = createStyledButton("Modifier Lieu", "\uD83D\uDD8C", "Modifier les détails d'un lieu");
        JButton btnDeleteLieu = createStyledButton("Supprimer Lieu", "\uD83D\uDDD1", "Supprimer un lieu");

        // Home navigation buttons with icons and tooltips
        JButton btnNavEmployes = createStyledButton("Employés", "\uD83D\uDC65", "Aller à la gestion des employés");
        JButton btnNavAffectations = createStyledButton("Affectations", "\uD83D\uDCCB", "Aller à la gestion des affectations");
        JButton btnNavLieux = createStyledButton("Lieux", "\uD83D\uDDFA", "Aller à la gestion des lieux");

        // Add action listeners for navigation buttons
        btnNavEmployes.addActionListener(e -> tabbedPane.setSelectedIndex(1));
        btnNavAffectations.addActionListener(e -> tabbedPane.setSelectedIndex(2));
        btnNavLieux.addActionListener(e -> tabbedPane.setSelectedIndex(3));

        // Add action listeners for Employe
        btnAfficherEmp.addActionListener(e -> afficherEmployes());
        btnRechercheEmp.addActionListener(e -> rechercherEmploye());
        btnNonAffectes.addActionListener(e -> afficherNonAffectes());
        btnCreateEmp.addActionListener(e -> createEmploye());
        btnUpdateEmp.addActionListener(e -> updateEmploye());
        btnDeleteEmp.addActionListener(e -> deleteEmploye());

        // Add action listeners for Affectation
        btnAfficherAffect.addActionListener(e -> afficherAffectations());
        btnCreateAffect.addActionListener(e -> createAffectation());
        btnUpdateAffect.addActionListener(e -> updateAffectation());
        btnDeleteAffect.addActionListener(e -> deleteAffectation());
        btnHistoriqueAffect.addActionListener(e -> historiqueAffectations());
        btnAffectDates.addActionListener(e -> affectationsParDates());
        btnGeneratePdf.addActionListener(e -> generatePdf());
        btnNotifyEmail.addActionListener(e -> notifyByEmail());

        // Add action listeners for Lieu
        btnAfficherLieu.addActionListener(e -> afficherLieux());
        btnCreateLieu.addActionListener(e -> createLieu());
        btnUpdateLieu.addActionListener(e -> updateLieu());
        btnDeleteLieu.addActionListener(e -> deleteLieu());

        // Add buttons to panels
        employePanel.add(btnAfficherEmp);
        employePanel.add(btnRechercheEmp);
        employePanel.add(btnNonAffectes);
        employePanel.add(btnCreateEmp);
        employePanel.add(btnUpdateEmp);
        employePanel.add(btnDeleteEmp);

        affectationPanel.add(btnAfficherAffect);
        affectationPanel.add(btnCreateAffect);
        affectationPanel.add(btnUpdateAffect);
        affectationPanel.add(btnDeleteAffect);
        affectationPanel.add(btnHistoriqueAffect);
        affectationPanel.add(btnAffectDates);
        affectationPanel.add(btnGeneratePdf);
        affectationPanel.add(btnNotifyEmail);

        lieuPanel.add(btnAfficherLieu);
        lieuPanel.add(btnCreateLieu);
        lieuPanel.add(btnUpdateLieu);
        lieuPanel.add(btnDeleteLieu);

        homePanel.add(btnNavEmployes);
        homePanel.add(btnNavAffectations);
        homePanel.add(btnNavLieux);

        // Add panels to tabs with custom colors
        tabbedPane.addTab("Accueil", createTitledPanel("Accueil", homeScrollPane, new Color(180, 200, 230))); // Soft blue-gray
        tabbedPane.addTab("Employés", createTitledPanel("Employés", employeScrollPane, new Color(200, 220, 200))); // Soft mint green
        tabbedPane.addTab("Affectations", createTitledPanel("Affectations", affectationScrollPane, new Color(220, 200, 230))); // Soft lavender
        tabbedPane.addTab("Lieux", createTitledPanel("Lieux", lieuScrollPane, new Color(230, 220, 200))); // Soft cream

        // Create header panel with enhanced styling
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(70, 130, 180)); // Steel blue
        headerPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        JLabel titleLabel = new JLabel("Gestion des Employés, Affectations et Lieux");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        JLabel subtitleLabel = new JLabel("Système de Gestion Administrative");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(220, 220, 220));
        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);

        // Layout frame
        setLayout(new BorderLayout());
        add(headerPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        add(outputScrollPane, BorderLayout.SOUTH);
    }

    private JPanel createTitledPanel(String title, JComponent contentPanel, Color bgColor) {
        JPanel titledPanel = new JPanel(new BorderLayout());
        titledPanel.setBackground(bgColor);
        titledPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(new Color(33, 33, 33));
        titleLabel.setBorder(new EmptyBorder(15, 20, 15, 20));
        titledPanel.add(titleLabel, BorderLayout.NORTH);
        titledPanel.add(contentPanel, BorderLayout.CENTER);
        return titledPanel;
    }

    private JButton createStyledButton(String text, String icon, String tooltip) {
        JButton button = new JButton("<html>" + icon + " " + text + "</html>");
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setToolTipText(tooltip);

        // Define a palette of soft, modern colors
        Color[] colorPalette = {
            new Color(100, 149, 237), // Cornflower blue
            new Color(255, 105, 97),  // Coral
            new Color(60, 179, 113),  // Medium sea green
            new Color(255, 215, 0),   // Gold
            new Color(147, 112, 219), // Medium purple
            new Color(240, 128, 128), // Light coral
            new Color(70, 130, 180),  // Steel blue
            new Color(218, 112, 214)  // Orchid
        };

        // Randomly select a color from the palette
        Random random = new Random();
        Color baseColor = colorPalette[random.nextInt(colorPalette.length)];

        // Calculate darker shades for hover and pressed states
        Color hoverColor = baseColor.darker();
        Color pressedColor = hoverColor.darker();

        button.setBackground(baseColor);

        // Add hover and pressed effects
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(hoverColor);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(baseColor);
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                button.setBackground(pressedColor);
            }
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                button.setBackground(hoverColor);
            }
        });

        return button;
    }

    // Employe methods
    private void afficherEmployes() {
        try {
            List<Employe> employes = employeService.getAllEmployes();
            StringBuilder sb = new StringBuilder();
            sb.append("Liste des employés :\n\n");
            sb.append(String.format("%-10s %-10s %-15s %-15s %-30s %-20s %-10s\n",
                "ID", "Civilité", "Nom", "Prénom", "Email", "Poste", "ID Lieu"));
            sb.append("-".repeat(110)).append("\n");
            for (Employe e : employes) {
                sb.append(String.format("%-10s %-10s %-15s %-15s %-30s %-20s %-10s\n",
                    e.getNumEmp(),
                    e.getCivilite() != null ? e.getCivilite() : "",
                    e.getNom() != null ? e.getNom() : "",
                    e.getPrenom() != null ? e.getPrenom() : "",
                    e.getMail() != null ? e.getMail() : "",
                    e.getPoste() != null ? e.getPoste() : "",
                    e.getIdLieu()));
            }
            output.setText(sb.toString());
        } catch (SQLException ex) {
            output.setText("Erreur SQL lors de l'affichage des employés : " + ex.getMessage() + " (SQLState: " + ex.getSQLState() + ")");
        } catch (Exception ex) {
            output.setText("Erreur inattendue lors de l'affichage des employés : " + ex.getMessage());
        }
    }

    private void rechercherEmploye() {
        try {
            String nom = JOptionPane.showInputDialog("Entrez le nom ou prénom à rechercher:");
            if (nom == null || nom.trim().isEmpty()) {
                output.setText("Erreur : Le terme de recherche est requis.");
                return;
            }
            List<Employe> resultats = employeService.searchEmployes(nom.trim());
            StringBuilder sb = new StringBuilder();
            sb.append("Résultat de recherche pour '" + nom + "' :\n\n");
            sb.append(String.format("%-10s %-10s %-15s %-15s %-30s %-20s %-10s\n",
                "ID", "Civilité", "Nom", "Prénom", "Email", "Poste", "ID Lieu"));
            sb.append("-".repeat(110)).append("\n");
            for (Employe e : resultats) {
                sb.append(String.format("%-10s %-10s %-15s %-15s %-30s %-20s %-10s\n",
                    e.getNumEmp(),
                    e.getCivilite() != null ? e.getCivilite() : "",
                    e.getNom() != null ? e.getNom() : "",
                    e.getPrenom() != null ? e.getPrenom() : "",
                    e.getMail() != null ? e.getMail() : "",
                    e.getPoste() != null ? e.getPoste() : "",
                    e.getIdLieu()));
            }
            output.setText(sb.toString());
        } catch (IllegalArgumentException ex) {
            output.setText("Erreur de recherche : " + ex.getMessage());
        } catch (SQLException ex) {
            output.setText("Erreur SQL lors de la recherche : " + ex.getMessage() + " (SQLState: " + ex.getSQLState() + ")");
        } catch (Exception ex) {
            output.setText("Erreur inattendue lors de la recherche : " + ex.getMessage());
        }
    }

    private void afficherNonAffectes() {
        try {
            List<Employe> resultats = employeService.getNonAffectes();
            StringBuilder sb = new StringBuilder();
            sb.append("Employés non affectés :\n\n");
            sb.append(String.format("%-10s %-10s %-15s %-15s %-30s %-20s %-10s\n",
                "ID", "Civilité", "Nom", "Prénom", "Email", "Poste", "ID Lieu"));
            sb.append("-".repeat(110)).append("\n");
            for (Employe e : resultats) {
                sb.append(String.format("%-10s %-10s %-15s %-15s %-30s %-20s %-10s\n",
                    e.getNumEmp(),
                    e.getCivilite() != null ? e.getCivilite() : "",
                    e.getNom() != null ? e.getNom() : "",
                    e.getPrenom() != null ? e.getPrenom() : "",
                    e.getMail() != null ? e.getMail() : "",
                    e.getPoste() != null ? e.getPoste() : "",
                    e.getIdLieu()));
            }
            output.setText(sb.toString());
        } catch (SQLException ex) {
            output.setText("Erreur SQL : " + ex.getMessage() + " (SQLState: " + ex.getSQLState() + ")");
        } catch (Exception ex) {
            output.setText("Erreur inattendue : " + ex.getMessage());
        }
    }

    private void createEmploye() {
        try {
            JTextField idField = new JTextField(10);
            JTextField civiliteField = new JTextField(10);
            JTextField nomField = new JTextField(10);
            JTextField prenomField = new JTextField(10);
            JTextField mailField = new JTextField(10);
            JTextField posteField = new JTextField(10);
            JTextField idLieuField = new JTextField(10);

            JPanel panel = new JPanel(new GridLayout(7, 2, 5, 5));
            panel.setBackground(new Color(245, 245, 250)); // Soft lavender
            panel.add(new JLabel("ID:"));
            panel.add(idField);
            panel.add(new JLabel("Civilité:"));
            panel.add(civiliteField);
            panel.add(new JLabel("Nom:"));
            panel.add(nomField);
            panel.add(new JLabel("Prénom:"));
            panel.add(prenomField);
            panel.add(new JLabel("Email:"));
            panel.add(mailField);
            panel.add(new JLabel("Poste:"));
            panel.add(posteField);
            panel.add(new JLabel("ID Lieu:"));
            panel.add(idLieuField);

            int result = JOptionPane.showConfirmDialog(null, panel, "Créer un nouvel employé", JOptionPane.OK_CANCEL_OPTION);
            if (result == JOptionPane.OK_OPTION) {
                if (idField.getText().trim().isEmpty()) {
                    throw new IllegalArgumentException("L'ID de l'employé est requis.");
                }
                if (nomField.getText().trim().isEmpty()) {
                    throw new IllegalArgumentException("Le nom de l'employé est requis.");
                }
                if (prenomField.getText().trim().isEmpty()) {
                    throw new IllegalArgumentException("Le prénom de l'employé est requis.");
                }
                if (idLieuField.getText().trim().isEmpty()) {
                    throw new IllegalArgumentException("L'ID du lieu est requis.");
                }

                Employe employe = new Employe(
                    idField.getText().trim(),
                    civiliteField.getText().trim(),
                    nomField.getText().trim(),
                    prenomField.getText().trim(),
                    mailField.getText().trim(),
                    posteField.getText().trim(),
                    idLieuField.getText().trim()
                );
                employeService.createEmploye(employe);
                output.setText("Employé créé avec succès :\n\n" +
                    String.format("%-10s %-10s %-15s %-15s %-30s %-20s %-10s\n",
                        "ID", "Civilité", "Nom", "Prénom", "Email", "Poste", "ID Lieu") +
                    "-".repeat(110) + "\n" +
                    String.format("%-10s %-10s %-15s %-15s %-30s %-20s %-10s\n",
                        employe.getNumEmp(),
                        employe.getCivilite() != null ? employe.getCivilite() : "",
                        employe.getNom() != null ? employe.getNom() : "",
                        employe.getPrenom() != null ? employe.getPrenom() : "",
                        employe.getMail() != null ? employe.getMail() : "",
                        employe.getPoste() != null ? employe.getPoste() : "",
                        employe.getIdLieu()));
            }
        } catch (IllegalArgumentException ex) {
            output.setText("Erreur de saisie : " + ex.getMessage());
        } catch (SQLException ex) {
            output.setText("Erreur SQL lors de la création : " + ex.getMessage() + " (SQLState: " + ex.getSQLState() + ")");
        } catch (Exception ex) {
            output.setText("Erreur inattendue lors de la création : " + ex.getMessage());
        }
    }

    private void updateEmploye() {
        try {
            String id = JOptionPane.showInputDialog("Entrez l'ID de l'employé à modifier:");
            if (id == null || id.trim().isEmpty()) {
                output.setText("Erreur : L'ID de l'employé est requis.");
                return;
            }
            List<Employe> employes = employeService.getAllEmployes();
            Employe employe = employes.stream()
                .filter(e -> e.getNumEmp().equals(id.trim()))
                .findFirst()
                .orElse(null);
            if (employe == null) {
                output.setText("Aucun employé trouvé avec l'ID : " + id);
                return;
            }

            JTextField civiliteField = new JTextField(employe.getCivilite(), 10);
            JTextField nomField = new JTextField(employe.getNom(), 10);
            JTextField prenomField = new JTextField(employe.getPrenom(), 10);
            JTextField mailField = new JTextField(employe.getMail(), 10);
            JTextField posteField = new JTextField(employe.getPoste(), 10);
            JTextField idLieuField = new JTextField(employe.getIdLieu(), 10);

            JPanel panel = new JPanel(new GridLayout(6, 2, 5, 5));
            panel.setBackground(new Color(245, 245, 250)); // Soft lavender
            panel.add(new JLabel("Civilité:"));
            panel.add(civiliteField);
            panel.add(new JLabel("Nom:"));
            panel.add(nomField);
            panel.add(new JLabel("Prénom:"));
            panel.add(prenomField);
            panel.add(new JLabel("Email:"));
            panel.add(mailField);
            panel.add(new JLabel("Poste:"));
            panel.add(posteField);
            panel.add(new JLabel("ID Lieu:"));
            panel.add(idLieuField);

            int result = JOptionPane.showConfirmDialog(null, panel, "Modifier l'employé", JOptionPane.OK_CANCEL_OPTION);
            if (result == JOptionPane.OK_OPTION) {
                if (nomField.getText().trim().isEmpty()) {
                    throw new IllegalArgumentException("Le nom de l'employé est requis.");
                }
                if (prenomField.getText().trim().isEmpty()) {
                    throw new IllegalArgumentException("Le prénom de l'employé est requis.");
                }
                if (idLieuField.getText().trim().isEmpty()) {
                    throw new IllegalArgumentException("L'ID du lieu est requis.");
                }

                employe.setCivilite(civiliteField.getText().trim());
                employe.setNom(nomField.getText().trim());
                employe.setPrenom(prenomField.getText().trim());
                employe.setMail(mailField.getText().trim());
                employe.setPoste(posteField.getText().trim());
                employe.setIdLieu(idLieuField.getText().trim());
                employeService.updateEmploye(employe);
                output.setText("Employé modifié avec succès :\n\n" +
                    String.format("%-10s %-10s %-15s %-15s %-30s %-20s %-10s\n",
                        "ID", "Civilité", "Nom", "Prénom", "Email", "Poste", "ID Lieu") +
                    "-".repeat(110) + "\n" +
                    String.format("%-10s %-10s %-15s %-15s %-30s %-20s %-10s\n",
                        employe.getNumEmp(),
                        employe.getCivilite() != null ? employe.getCivilite() : "",
                        employe.getNom() != null ? employe.getNom() : "",
                        employe.getPrenom() != null ? employe.getPrenom() : "",
                        employe.getMail() != null ? employe.getMail() : "",
                        employe.getPoste() != null ? employe.getPoste() : "",
                        employe.getIdLieu()));
            }
        } catch (IllegalArgumentException ex) {
            output.setText("Erreur de saisie : " + ex.getMessage());
        } catch (SQLException ex) {
            output.setText("Erreur SQL lors de la modification : " + ex.getMessage() + " (SQLState: " + ex.getSQLState() + ")");
        } catch (Exception ex) {
            output.setText("Erreur inattendue lors de la modification : " + ex.getMessage());
        }
    }

    private void deleteEmploye() {
        try {
            String id = JOptionPane.showInputDialog("Entrez l'ID de l'employé à supprimer:");
            if (id == null || id.trim().isEmpty()) {
                output.setText("Erreur : L'ID de l'employé est requis.");
                return;
            }
            employeService.deleteEmploye(id.trim());
            output.setText("Employé supprimé avec succès : ID " + id);
        } catch (SQLException ex) {
            output.setText("Erreur SQL lors de la suppression : " + ex.getMessage() + " (SQLState: " + ex.getSQLState() + ")");
        } catch (Exception ex) {
            output.setText("Erreur inattendue lors de la suppression : " + ex.getMessage());
        }
    }

    // Affectation methods
    private void afficherAffectations() {
        try {
            List<Affectation> list = affectationService.getAllAffectations();
            StringBuilder sb = new StringBuilder();
            sb.append("Liste des affectations :\n\n");
            sb.append(String.format("%-12s %-10s %-12s %-12s %-15s %-15s\n",
                "Num Affect", "Num Employé", "Ancien Lieu", "Nouveau Lieu", "Date Affect", "Date Prise"));
            sb.append("-".repeat(80)).append("\n");
            for (Affectation a : list) {
                sb.append(String.format("%-12s %-10s %-12s %-12s %-15s %-15s\n",
                    a.getNumAffect(),
                    a.getNumEmp(),
                    a.getAncienLieu() != null ? a.getAncienLieu() : "",
                    a.getNouveauLieu(),
                    a.getDateAffect().toString(),
                    a.getDatePriseService().toString()));
            }
            output.setText(sb.toString());
        } catch (SQLException ex) {
            output.setText("Erreur SQL lors de l'affichage des affectations : " + ex.getMessage() + " (SQLState: " + ex.getSQLState() + ")");
        } catch (Exception ex) {
            output.setText("Erreur inattendue lors de l'affichage des affectations : " + ex.getMessage());
        }
    }

    private void createAffectation() {
        try {
            JTextField numAffectField = new JTextField(10);
            JTextField numEmpField = new JTextField(10);
            JTextField ancienLieuField = new JTextField(10);
            JTextField nouveauLieuField = new JTextField(10);
            JTextField dateAffectField = new JTextField("2023-01-01", 10);
            JTextField datePriseServiceField = new JTextField("2023-01-01", 10);

            JPanel panel = new JPanel(new GridLayout(6, 2, 5, 5));
            panel.setBackground(new Color(245, 245, 250)); // Soft lavender
            panel.add(new JLabel("Num Affectation:"));
            panel.add(numAffectField);
            panel.add(new JLabel("Num Employé:"));
            panel.add(numEmpField);
            panel.add(new JLabel("Ancien Lieu:"));
            panel.add(ancienLieuField);
            panel.add(new JLabel("Nouveau Lieu:"));
            panel.add(nouveauLieuField);
            panel.add(new JLabel("Date Affectation (YYYY-MM-DD):"));
            panel.add(dateAffectField);
            panel.add(new JLabel("Date Prise Service (YYYY-MM-DD):"));
            panel.add(datePriseServiceField);

            int result = JOptionPane.showConfirmDialog(null, panel, "Créer une nouvelle affectation", JOptionPane.OK_CANCEL_OPTION);
            if (result == JOptionPane.OK_OPTION) {
                if (numAffectField.getText().trim().isEmpty()) {
                    throw new IllegalArgumentException("L'ID de l'affectation est requis.");
                }
                if (numEmpField.getText().trim().isEmpty()) {
                    throw new IllegalArgumentException("L'ID de l'employé est requis.");
                }
                if (nouveauLieuField.getText().trim().isEmpty()) {
                    throw new IllegalArgumentException("Le nouveau lieu est requis.");
                }
                LocalDate dateAffect, datePriseService;
                try {
                    dateAffect = LocalDate.parse(dateAffectField.getText().trim());
                } catch (DateTimeParseException ex) {
                    throw new IllegalArgumentException("La date d'affectation doit être au format YYYY-MM-DD.");
                }
                try {
                    datePriseService = LocalDate.parse(datePriseServiceField.getText().trim());
                } catch (DateTimeParseException ex) {
                    throw new IllegalArgumentException("La date de prise de service doit être au format YYYY-MM-DD.");
                }

                Affectation affectation = new Affectation(
                    numAffectField.getText().trim(),
                    numEmpField.getText().trim(),
                    ancienLieuField.getText().trim(),
                    nouveauLieuField.getText().trim(),
                    dateAffect,
                    datePriseService
                );
                affectationService.createAffectation(affectation);
                output.setText("Affectation créée avec succès :\n\n" +
                    String.format("%-12s %-10s %-12s %-12s %-15s %-15s\n",
                        "Num Affect", "Num Employé", "Ancien Lieu", "Nouveau Lieu", "Date Affect", "Date Prise") +
                    "-".repeat(80) + "\n" +
                    String.format("%-12s %-10s %-12s %-12s %-15s %-15s\n",
                        affectation.getNumAffect(),
                        affectation.getNumEmp(),
                        affectation.getAncienLieu() != null ? affectation.getAncienLieu() : "",
                        affectation.getNouveauLieu(),
                        affectation.getDateAffect().toString(),
                        affectation.getDatePriseService().toString()));
            }
        } catch (IllegalArgumentException ex) {
            output.setText("Erreur de saisie : " + ex.getMessage());
        } catch (SQLException ex) {
            output.setText("Erreur SQL lors de la création : " + ex.getMessage() + " (SQLState: " + ex.getSQLState() + ")");
        } catch (Exception ex) {
            output.setText("Erreur inattendue lors de la création : " + ex.getMessage());
        }
    }

    private void updateAffectation() {
        try {
            String id = JOptionPane.showInputDialog("Entrez l'ID de l'affectation à modifier:");
            if (id == null || id.trim().isEmpty()) {
                output.setText("Erreur : L'ID de l'affectation est requis.");
                return;
            }
            List<Affectation> affectations = affectationService.getAllAffectations();
            Affectation affectation = affectations.stream()
                .filter(a -> a.getNumAffect().equals(id.trim()))
                .findFirst()
                .orElse(null);
            if (affectation == null) {
                output.setText("Aucune affectation trouvée avec l'ID : " + id);
                return;
            }

            JTextField numEmpField = new JTextField(affectation.getNumEmp(), 10);
            JTextField ancienLieuField = new JTextField(affectation.getAncienLieu(), 10);
            JTextField nouveauLieuField = new JTextField(affectation.getNouveauLieu(), 10);
            JTextField dateAffectField = new JTextField(affectation.getDateAffect().toString(), 10);
            JTextField datePriseServiceField = new JTextField(affectation.getDatePriseService().toString(), 10);

            JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));
            panel.setBackground(new Color(245, 245, 250)); // Soft lavender
            panel.add(new JLabel("Num Employé:"));
            panel.add(numEmpField);
            panel.add(new JLabel("Ancien Lieu:"));
            panel.add(ancienLieuField);
            panel.add(new JLabel("Nouveau Lieu:"));
            panel.add(nouveauLieuField);
            panel.add(new JLabel("Date Affectation (YYYY-MM-DD):"));
            panel.add(dateAffectField);
            panel.add(new JLabel("Date Prise Service (YYYY-MM-DD):"));
            panel.add(datePriseServiceField);

            int result = JOptionPane.showConfirmDialog(null, panel, "Modifier l'affectation", JOptionPane.OK_CANCEL_OPTION);
            if (result == JOptionPane.OK_OPTION) {
                if (numEmpField.getText().trim().isEmpty()) {
                    throw new IllegalArgumentException("L'ID de l'employé est requis.");
                }
                if (nouveauLieuField.getText().trim().isEmpty()) {
                    throw new IllegalArgumentException("Le nouveau lieu est requis.");
                }
                LocalDate dateAffect, datePriseService;
                try {
                    dateAffect = LocalDate.parse(dateAffectField.getText().trim());
                } catch (DateTimeParseException ex) {
                    throw new IllegalArgumentException("La date d'affectation doit être au format YYYY-MM-DD.");
                }
                try {
                    datePriseService = LocalDate.parse(datePriseServiceField.getText().trim());
                } catch (DateTimeParseException ex) {
                    throw new IllegalArgumentException("La date de prise de service doit être au format YYYY-MM-DD.");
                }

                affectation.setNumEmp(numEmpField.getText().trim());
                affectation.setAncienLieu(ancienLieuField.getText().trim());
                affectation.setNouveauLieu(nouveauLieuField.getText().trim());
                affectation.setDateAffect(dateAffect);
                affectation.setDatePriseService(datePriseService);
                affectationService.updateAffectation(affectation);
                output.setText("Affectation modifiée avec succès :\n\n" +
                    String.format("%-12s %-10s %-12s %-12s %-15s %-15s\n",
                        "Num Affect", "Num Employé", "Ancien Lieu", "Nouveau Lieu", "Date Affect", "Date Prise") +
                    "-".repeat(80) + "\n" +
                    String.format("%-12s %-10s %-12s %-12s %-15s %-15s\n",
                        affectation.getNumAffect(),
                        affectation.getNumEmp(),
                        affectation.getAncienLieu() != null ? affectation.getAncienLieu() : "",
                        affectation.getNouveauLieu(),
                        affectation.getDateAffect().toString(),
                        affectation.getDatePriseService().toString()));
            }
        } catch (IllegalArgumentException ex) {
            output.setText("Erreur de saisie : " + ex.getMessage());
        } catch (SQLException ex) {
            output.setText("Erreur SQL lors de la modification : " + ex.getMessage() + " (SQLState: " + ex.getSQLState() + ")");
        } catch (Exception ex) {
            output.setText("Erreur inattendue lors de la modification : " + ex.getMessage());
        }
    }

    private void deleteAffectation() {
        try {
            String id = JOptionPane.showInputDialog("Entrez l'ID de l'affectation à supprimer:");
            if (id == null || id.trim().isEmpty()) {
                output.setText("Erreur : L'ID de l'affectation est requis.");
                return;
            }
            affectationService.deleteAffectation(id.trim());
            output.setText("Affectation supprimée avec succès : ID " + id);
        } catch (SQLException ex) {
            output.setText("Erreur SQL lors de la suppression : " + ex.getMessage() + " (SQLState: " + ex.getSQLState() + ")");
        } catch (Exception ex) {
            output.setText("Erreur inattendue lors de la suppression : " + ex.getMessage());
        }
    }

    private void historiqueAffectations() {
        try {
            String numEmp = JOptionPane.showInputDialog("Entrez l'ID de l'employé pour l'historique:");
            if (numEmp == null || numEmp.trim().isEmpty()) {
                output.setText("Erreur : L'ID de l'employé est requis.");
                return;
            }
            List<Affectation> resultats = affectationService.getHistoriqueAffectations(numEmp.trim());
            StringBuilder sb = new StringBuilder();
            sb.append("Historique des affectations pour l'employé " + numEmp + " :\n\n");
            sb.append(String.format("%-12s %-10s %-12s %-12s %-15s %-15s\n",
                "Num Affect", "Num Employé", "Ancien Lieu", "Nouveau Lieu", "Date Affect", "Date Prise"));
            sb.append("-".repeat(80)).append("\n");
            for (Affectation a : resultats) {
                sb.append(String.format("%-12s %-10s %-12s %-12s %-15s %-15s\n",
                    a.getNumAffect(),
                    a.getNumEmp(),
                    a.getAncienLieu() != null ? a.getAncienLieu() : "",
                    a.getNouveauLieu(),
                    a.getDateAffect().toString(),
                    a.getDatePriseService().toString()));
            }
            output.setText(sb.toString());
        } catch (SQLException ex) {
            output.setText("Erreur SQL lors de la recherche de l'historique : " + ex.getMessage() + " (SQLState: " + ex.getSQLState() + ")");
        } catch (Exception ex) {
            output.setText("Erreur inattendue lors de la recherche de l'historique : " + ex.getMessage());
        }
    }

    private void affectationsParDates() {
        try {
            JTextField startDateField = new JTextField("2023-01-01", 10);
            JTextField endDateField = new JTextField("2023-12-31", 10);

            JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
            panel.setBackground(new Color(245, 245, 250)); // Soft lavender
            panel.add(new JLabel("Date de début (YYYY-MM-DD):"));
            panel.add(startDateField);
            panel.add(new JLabel("Date de fin (YYYY-MM-DD):"));
            panel.add(endDateField);

            int result = JOptionPane.showConfirmDialog(null, panel, "Affectations par dates", JOptionPane.OK_CANCEL_OPTION);
            if (result == JOptionPane.OK_OPTION) {
                String startDateText = startDateField.getText().trim();
                String endDateText = endDateField.getText().trim();
                if (startDateText.isEmpty() || endDateText.isEmpty()) {
                    output.setText("Erreur : Les dates de début et de fin sont requises.");
                    return;
                }
                LocalDate startDate, endDate;
                try {
                    startDate = LocalDate.parse(startDateText);
                } catch (DateTimeParseException ex) {
                    output.setText("Erreur : La date de début doit être au format YYYY-MM-DD.");
                    return;
                }
                try {
                    endDate = LocalDate.parse(endDateText);
                } catch (DateTimeParseException ex) {
                    output.setText("Erreur : La date de fin doit être au format YYYY-MM-DD.");
                    return;
                }
                List<Affectation> resultats = affectationService.getAffectationsBetweenDates(startDate, endDate);
                StringBuilder sb = new StringBuilder();
                sb.append("Affectations entre " + startDate + " et " + endDate + " :\n\n");
                sb.append(String.format("%-12s %-10s %-12s %-12s %-15s %-15s\n",
                    "Num Affect", "Num Employé", "Ancien Lieu", "Nouveau Lieu", "Date Affect", "Date Prise"));
                sb.append("-".repeat(80)).append("\n");
                for (Affectation a : resultats) {
                    sb.append(String.format("%-12s %-10s %-12s %-12s %-15s %-15s\n",
                        a.getNumAffect(),
                        a.getNumEmp(),
                        a.getAncienLieu() != null ? a.getAncienLieu() : "",
                        a.getNouveauLieu(),
                        a.getDateAffect().toString(),
                        a.getDatePriseService().toString()));
                }
                output.setText(sb.toString());
            }
        } catch (SQLException ex) {
            output.setText("Erreur SQL lors de la recherche par dates : " + ex.getMessage() + " (SQLState: " + ex.getSQLState() + ")");
        } catch (Exception ex) {
            output.setText("Erreur inattendue lors de la recherche par dates : " + ex.getMessage());
        }
    }

    private void generatePdf() {
        try {
            String id = JOptionPane.showInputDialog("Entrez l'ID de l'affectation pour générer le PDF:");
            if (id == null || id.trim().isEmpty()) {
                output.setText("Erreur : L'ID de l'affectation est requis.");
                return;
            }
            List<Affectation> affectations = affectationService.getAllAffectations();
            Affectation affectation = affectations.stream()
                .filter(a -> a.getNumAffect().equals(id.trim()))
                .findFirst()
                .orElse(null);
            if (affectation == null) {
                output.setText("Aucune affectation trouvée avec l'ID : " + id);
                return;
            }
            Employe employe = employeDAO.findAll().stream()
                .filter(e -> e.getNumEmp().equals(affectation.getNumEmp()))
                .findFirst()
                .orElse(null);
            if (employe == null) {
                output.setText("Aucun employé trouvé avec l'ID : " + affectation.getNumEmp());
                return;
            }
            String pdfPath = "output/arrete_affectation_" + affectation.getNumAffect() + ".pdf";
            PdfGenerator.generateArreteAffectation(employe, affectation, pdfPath);
            output.setText("PDF généré avec succès : " + pdfPath);
        } catch (SQLException ex) {
            output.setText("Erreur SQL lors de la génération du PDF : " + ex.getMessage() + " (SQLState: " + ex.getSQLState() + ")");
        } catch (Exception ex) {
            output.setText("Erreur inattendue lors de la génération du PDF : " + ex.getMessage());
        }
    }

    private void notifyByEmail() {
        try {
            String id = JOptionPane.showInputDialog("Entrez l'ID de l'affectation pour envoyer la notification:");
            if (id == null || id.trim().isEmpty()) {
                output.setText("Erreur : L'ID de l'affectation est requis.");
                return;
            }
            List<Affectation> affectations = affectationService.getAllAffectations();
            Affectation affectation = affectations.stream()
                .filter(a -> a.getNumAffect().equals(id.trim()))
                .findFirst()
                .orElse(null);
            if (affectation == null) {
                output.setText("Aucune affectation trouvée avec l'ID : " + id);
                return;
            }
            Employe employe = employeDAO.findAll().stream()
                .filter(e -> e.getNumEmp().equals(affectation.getNumEmp()))
                .findFirst()
                .orElse(null);
            if (employe == null) {
                output.setText("Aucun employé trouvé avec l'ID : " + affectation.getNumEmp());
                return;
            }
            if (employe.getMail() == null || employe.getMail().trim().isEmpty()) {
                output.setText("Erreur : L'employé n'a pas d'adresse email valide.");
                return;
            }
            EmailSender.sendNotification(employe, affectation);
            output.setText("Notification envoyée avec succès à : " + employe.getMail());
        } catch (SQLException ex) {
            output.setText("Erreur SQL lors de l'envoi de la notification : " + ex.getMessage() + " (SQLState: " + ex.getSQLState() + ")");
        } catch (javax.mail.MessagingException ex) {
            output.setText("Erreur lors de l'envoi de l'email : " + ex.getMessage());
        } catch (Exception ex) {
            output.setText("Erreur inattendue lors de l'envoi de la notification : " + ex.getMessage());
        }
    }

    // Lieu methods
    private void afficherLieux() {
        try {
            List<Lieu> lieux = lieuService.getAllLieux();
            StringBuilder sb = new StringBuilder();
            sb.append("Liste des lieux :\n\n");
            sb.append(String.format("%-10s %-20s %-20s\n",
                "ID Lieu", "Designation", "Province"));
            sb.append("-".repeat(50)).append("\n");
            for (Lieu l : lieux) {
                sb.append(String.format("%-10s %-20s %-20s\n",
                    l.getIdLieu(),
                    l.getDesign() != null ? l.getDesign() : "",
                    l.getProvince() != null ? l.getProvince() : ""));
            }
            output.setText(sb.toString());
        } catch (SQLException ex) {
            output.setText("Erreur SQL lors de l'affichage des lieux : " + ex.getMessage() + " (SQLState: " + ex.getSQLState() + ")");
        } catch (Exception ex) {
            output.setText("Erreur inattendue lors de l'affichage des lieux : " + ex.getMessage());
        }
    }

    private void createLieu() {
        try {
            JTextField idLieuField = new JTextField(10);
            JTextField designField = new JTextField(10);
            JTextField provinceField = new JTextField(10);

            JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
            panel.setBackground(new Color(245, 245, 250)); // Soft lavender
            panel.add(new JLabel("ID Lieu:"));
            panel.add(idLieuField);
            panel.add(new JLabel("Designation:"));
            panel.add(designField);
            panel.add(new JLabel("Province:"));
            panel.add(provinceField);

            int result = JOptionPane.showConfirmDialog(null, panel, "Créer un nouveau lieu", JOptionPane.OK_CANCEL_OPTION);
            if (result == JOptionPane.OK_OPTION) {
                String idLieu = idLieuField.getText().trim();
                if (idLieu.isEmpty()) {
                    output.setText("Erreur : L'ID du lieu est requis.");
                    return;
                }
                Lieu lieu = new Lieu(
                    idLieu,
                    designField.getText().trim(),
                    provinceField.getText().trim()
                );
                lieuService.createLieu(lieu);
                output.setText("Lieu créé avec succès :\n\n" +
                    String.format("%-10s %-20s %-20s\n",
                        "ID Lieu", "Designation", "Province") +
                    "-".repeat(50) + "\n" +
                    String.format("%-10s %-20s %-20s\n",
                        lieu.getIdLieu(),
                        lieu.getDesign() != null ? lieu.getDesign() : "",
                        lieu.getProvince() != null ? lieu.getProvince() : ""));
            }
        } catch (SQLException ex) {
            output.setText("Erreur SQL lors de la création : " + ex.getMessage() + " (SQLState: " + ex.getSQLState() + ")");
        } catch (Exception ex) {
            output.setText("Erreur inattendue lors de la création : " + ex.getMessage());
        }
    }

    private void updateLieu() {
        try {
            String id = JOptionPane.showInputDialog("Entrez l'ID du lieu à modifier:");
            if (id == null || id.trim().isEmpty()) {
                output.setText("Erreur : L'ID du lieu est requis.");
                return;
            }
            List<Lieu> lieux = lieuService.getAllLieux();
            Lieu lieu = lieux.stream()
                .filter(l -> l.getIdLieu().equals(id.trim()))
                .findFirst()
                .orElse(null);
            if (lieu == null) {
                output.setText("Aucun lieu trouvé avec l'ID : " + id);
                return;
            }

            JTextField designField = new JTextField(lieu.getDesign(), 10);
            JTextField provinceField = new JTextField(lieu.getProvince(), 10);

            JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
            panel.setBackground(new Color(245, 245, 250)); // Soft lavender
            panel.add(new JLabel("Designation:"));
            panel.add(designField);
            panel.add(new JLabel("Province:"));
            panel.add(provinceField);

            int result = JOptionPane.showConfirmDialog(null, panel, "Modifier le lieu", JOptionPane.OK_CANCEL_OPTION);
            if (result == JOptionPane.OK_OPTION) {
                lieu.setDesign(designField.getText().trim());
                lieu.setProvince(provinceField.getText().trim());
                lieuService.updateLieu(lieu);
                output.setText("Lieu modifié avec succès :\n\n" +
                    String.format("%-10s %-20s %-20s\n",
                        "ID Lieu", "Designation", "Province") +
                    "-".repeat(50) + "\n" +
                    String.format("%-10s %-20s %-20s\n",
                        lieu.getIdLieu(),
                        lieu.getDesign() != null ? lieu.getDesign() : "",
                        lieu.getProvince() != null ? lieu.getProvince() : ""));
            }
        } catch (SQLException ex) {
            output.setText("Erreur SQL lors de la modification : " + ex.getMessage() + " (SQLState: " + ex.getSQLState() + ")");
        } catch (Exception ex) {
            output.setText("Erreur inattendue lors de la modification : " + ex.getMessage());
        }
    }

    private void deleteLieu() {
        try {
            String id = JOptionPane.showInputDialog("Entrez l'ID du lieu à supprimer:");
            if (id == null || id.trim().isEmpty()) {
                output.setText("Erreur : L'ID du lieu est requis.");
                return;
            }
            lieuService.deleteLieu(id.trim());
            output.setText("Lieu supprimé avec succès : ID " + id);
        } catch (SQLException ex) {
            output.setText("Erreur SQL lors de la suppression : " + ex.getMessage() + " (SQLState: " + ex.getSQLState() + ")");
        } catch (Exception ex) {
            output.setText("Erreur inattendue lors de la suppression : " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

            LieuDAO lieuDAO = new LieuDAO();
            EmployeService employeService = new EmployeService();
            AffectationDAO affectationDAO = new AffectationDAO();

            try {
                lieuDAO.create(new Lieu("L001", "Finarantsoa", "Fianarantsoa"));
            } catch (SQLException e) {
                if (e.getSQLState() != null && e.getSQLState().equals("23505")) {
                    System.out.println("Lieu L001 existe déjà, insertion ignorée.");
                } else {
                    throw e;
                }
            }
            try {
                lieuDAO.create(new Lieu("L002", "Antananarivo", "Antananarivo"));
            } catch (SQLException e) {
                if (e.getSQLState() != null && e.getSQLState().equals("23505")) {
                    System.out.println("Lieu L002 existe déjà, insertion ignorée.");
                } else {
                    throw e;
                }
            }

            try {
                Employe employe = new Employe("EMP001", "Mr", "RAKOTO", "Bernard", "bernard.rakoto@example.com", "Réceptionniste", "L001");
                employeService.createEmploye(employe);
            } catch (SQLException e) {
                if (e.getSQLState() != null && e.getSQLState().equals("23505")) {
                    System.out.println("Employé EMP001 existe déjà, insertion ignorée.");
                } else {
                    throw e;
                }
            }

            try {
                Affectation affectation = new Affectation("AFF001", "EMP001", "L001", "L002", LocalDate.of(2023, 4, 23), LocalDate.of(2023, 4, 30));
                if (!affectationDAO.exists(affectation.getNumAffect())) {
                    affectationDAO.create(affectation);
                    Employe employe = employeService.getAllEmployes().stream()
                        .filter(e -> e.getNumEmp().equals("EMP001"))
                        .findFirst()
                        .orElse(null);
                    if (employe != null) {
                        PdfGenerator.generateArreteAffectation(employe, affectation, "output/arrete_affectation_AFF001.pdf");
                        EmailSender.sendNotification(employe, affectation);
                    }
                } else {
                    System.out.println("Affectation AFF001 existe déjà, insertion ignorée.");
                }
            } catch (SQLException e) {
                if (e.getSQLState() != null && e.getSQLState().equals("23505")) {
                    System.out.println("Affectation AFF001 existe déjà, insertion ignorée.");
                } else {
                    throw e;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Erreur lors de l'initialisation des données : " + e.getMessage());
        }

        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}