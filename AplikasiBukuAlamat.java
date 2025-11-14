import javax.swing.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

public class AplikasiBukuAlamat {

    private JFrame frame;
    private DefaultListModel<Contact> listModel;
    private JList<Contact> contactList;
    private JTextField tfSearch;
    private JTextField tfName, tfPhone, tfEmail;
    private JTextArea taAddress;
    private JButton btnAdd, btnEdit, btnDelete, btnSave, btnLoad, btnClear;

    private final File STORAGE_FILE = new File("contacts.csv");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AplikasiBukuAlamat().createAndShowGUI());
    }

    static class Contact {
        private String name, phone, email, address;

        public Contact(String name, String phone, String email, String address) {
            this.name = name == null ? "" : name;
            this.phone = phone == null ? "" : phone;
            this.email = email == null ? "" : email;
            this.address = address == null ? "" : address;
        }

        public String getName() { return name; }
        public String getPhone() { return phone; }
        public String getEmail() { return email; }
        public String getAddress() { return address; }

        public void setName(String s) { name = s; }
        public void setPhone(String s) { phone = s; }
        public void setEmail(String s) { email = s; }
        public void setAddress(String s) { address = s; }

        @Override
        public String toString() {
            return name + (phone.isEmpty() ? "" : " — " + phone);
        }

        public String toCSVLine() {
            return name + "," + phone + "," + email + "," + address.replace("\n","\\n");
        }

        public static Contact fromCSVLine(String line) {
            String[] p = line.split(",", 4);
            if (p.length < 4) return new Contact("","","","");
            return new Contact(p[0], p[1], p[2], p[3].replace("\\n","\n"));
        }
    }

    private void createAndShowGUI() {

        UIManager.put("Panel.background", new Color(248, 248, 248));
        UIManager.put("Button.background", new Color(220, 230, 255));
        UIManager.put("Button.focus", new Color(180, 200, 240));
        UIManager.put("TextField.background", Color.white);
        UIManager.put("TextArea.background", Color.white);

        frame = new JFrame("Aplikasi Buku Alamat - UTS");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(880, 520);
        frame.setLocationRelativeTo(null);

        frame.setLayout(new BorderLayout(12,12));
        frame.add(buildLeftPanel(), BorderLayout.WEST);
        frame.add(buildRightPanel(), BorderLayout.CENTER);
        frame.add(buildBottomPanel(), BorderLayout.SOUTH);

        loadContactsFromFile();

        frame.setVisible(true);
    }

    private JPanel buildLeftPanel() {
        JPanel left = new JPanel(new BorderLayout(10,10));
        left.setPreferredSize(new Dimension(300, 0));
        left.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 0));
        left.setBackground(new Color(243, 243, 243));

        JLabel lblSearch = new JLabel("Pencarian:");
        lblSearch.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        tfSearch = new JTextField();
        tfSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { applyFilter(); }
            public void removeUpdate(DocumentEvent e) { applyFilter(); }
            public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });

        listModel = new DefaultListModel<>();
        contactList = new JList<>(listModel);
        contactList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        contactList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        contactList.addListSelectionListener(e -> populateFieldsFromSelection());

        JScrollPane sp = new JScrollPane(contactList);

        left.add(lblSearch, BorderLayout.NORTH);
        left.add(tfSearch, BorderLayout.NORTH);
        left.add(sp, BorderLayout.CENTER);

        return left;
    }

    private JPanel buildRightPanel() {
        JPanel right = new JPanel(new BorderLayout(10,10));
        right.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6,6,6,6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font f12 = new Font("Segoe UI", Font.PLAIN, 12);

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Nama:"), gbc);
        tfName = new JTextField();
        tfName.setFont(f12);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
        form.add(tfName, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        form.add(new JLabel("Telepon:"), gbc);
        tfPhone = new JTextField();
        tfPhone.setFont(f12);
        gbc.gridx = 1; gbc.gridy = 1;
        form.add(tfPhone, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        form.add(new JLabel("Email:"), gbc);
        tfEmail = new JTextField();
        tfEmail.setFont(f12);
        gbc.gridx = 1; gbc.gridy = 2;
        form.add(tfEmail, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.NORTH;
        form.add(new JLabel("Alamat:"), gbc);

        taAddress = new JTextArea(6, 20);
        taAddress.setFont(f12);
        taAddress.setLineWrap(true);
        JScrollPane sp = new JScrollPane(taAddress);

        gbc.gridx = 1; gbc.gridy = 3;
        gbc.fill = GridBagConstraints.BOTH;
        form.add(sp, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setOpaque(false);

        btnAdd    = coloredButton("Tambah");
        btnEdit   = coloredButton("Ubah");
        btnDelete = coloredButton("Hapus");
        btnClear  = coloredButton("Bersihkan");

        btnAdd.addActionListener(e -> onAdd());
        btnEdit.addActionListener(e -> onEdit());
        btnDelete.addActionListener(e -> onDelete());
        btnClear.addActionListener(e -> clearForm());

        btnPanel.add(btnAdd);
        btnPanel.add(btnEdit);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);

        right.add(form, BorderLayout.CENTER);
        right.add(btnPanel, BorderLayout.SOUTH);

        return right;
    }

    private JPanel buildBottomPanel() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        bottom.setOpaque(false);

        btnSave = coloredButton("Simpan ke file");
        btnLoad = coloredButton("Muat dari file");

        btnSave.addActionListener(e -> saveContactsToFile());
        btnLoad.addActionListener(e -> loadContactsFromFile());

        bottom.add(btnSave);
        bottom.add(btnLoad);

        JLabel hint = new JLabel("(File: contacts.csv)");
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        bottom.add(hint);

        return bottom;
    }

    private JButton coloredButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.setBackground(new Color(200, 215, 255));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(6,12,6,12));
        return btn;
    }

    private void applyFilter() {
        String q = tfSearch.getText().toLowerCase();
        java.util.List<Contact> all = getAllContactsFromModel();

        listModel.clear();
        for (Contact c : all) {
            if (c.getName().toLowerCase().contains(q) ||
                c.getPhone().toLowerCase().contains(q))
                listModel.addElement(c);
        }
    }

    private java.util.List<Contact> getAllContactsFromModel() {
        java.util.List<Contact> list = new ArrayList<>();
        for (int i = 0; i < listModel.size(); i++)
            list.add(listModel.get(i));
        return list;
    }

    private void populateFieldsFromSelection() {
        Contact c = contactList.getSelectedValue();
        if (c == null) return;
        tfName.setText(c.getName());
        tfPhone.setText(c.getPhone());
        tfEmail.setText(c.getEmail());
        taAddress.setText(c.getAddress());
    }

    private void clearForm() {
        tfName.setText("");
        tfPhone.setText("");
        tfEmail.setText("");
        taAddress.setText("");
        contactList.clearSelection();
    }

    private void onAdd() {
        if (tfName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Nama wajib diisi");
            return;
        }
        listModel.addElement(new Contact(
                tfName.getText(),
                tfPhone.getText(),
                tfEmail.getText(),
                taAddress.getText()
        ));
        clearForm();
    }

    private void onEdit() {
        int idx = contactList.getSelectedIndex();
        if (idx == -1) return;

        Contact c = listModel.get(idx);
        c.setName(tfName.getText());
        c.setPhone(tfPhone.getText());
        c.setEmail(tfEmail.getText());
        c.setAddress(taAddress.getText());

        listModel.set(idx, c);
    }

    private void onDelete() {
        int idx = contactList.getSelectedIndex();
        if (idx == -1) return;

        if (JOptionPane.showConfirmDialog(frame,
                "Hapus kontak ini?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION)
            listModel.remove(idx);

        clearForm();
    }

    private void saveContactsToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(STORAGE_FILE))) {
            for (int i = 0; i < listModel.size(); i++)
                pw.println(listModel.get(i).toCSVLine());

            JOptionPane.showMessageDialog(frame, "Tersimpan!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Gagal: " + ex.getMessage());
        }
    }

    private void loadContactsFromFile() {
        if (!STORAGE_FILE.exists()) return;

        listModel.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(STORAGE_FILE))) {
            String line;
            while ((line = br.readLine()) != null)
                listModel.addElement(Contact.fromCSVLine(line));

            JOptionPane.showMessageDialog(frame, "Data dimuat!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Gagal: " + ex.getMessage());
        }
    }
}
