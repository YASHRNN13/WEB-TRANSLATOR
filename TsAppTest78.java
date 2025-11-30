import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.*;
import javax.sound.sampled.*;
import org.json.JSONArray;
import org.json.JSONObject;
import org.vosk.Model;
import org.vosk.Recognizer;

public class TsAppTest78 extends JFrame {

    private static final String VOSK_MODELS_ROOT = "D:\\voice input modules";

    private JTextArea inputArea, outputArea;
    private JComboBox<String> fromLang, toLang;
    private JButton btnTranslate, btnSpeak, btnSwap, btnClear, btnHistory;

    private JDialog speakDialog;
    private JComboBox<String> speakLangCombo;
    private JButton btnStartListening;
    private JLabel speakStatus;
    private Model voskModelInUse;

    // ===== Translation languages =====
    private static final String[][] TRANSLATE_LANGS = new String[][]{
        {"ar - Arabic","ar"},{"bn - Bengali","bn"},{"en - English","en"},
        {"es - Spanish","es"},{"fr - French","fr"},{"ge - German","ge"},
        {"gu - Gujarati","gu"},{"hi - Hindi","hi"},{"it - Italian","it"},
        {"ja - Japanese","ja"},{"ko - Korean","ko"},{"ml - Malayalam","ml"},
        {"pl - Polish","pl"},{"pt - Portuguese","pt"},{"ru - Russian","ru"},
        {"te - Telugu","te"},{"zh - Chinese","zh"}
    };

    private static final String[][] SPEAK_LANGS = new String[][]{
        {"ar - Arabic","ar"},{"bn - Bengali","bn"},{"en - English (India)","en-in"},
        {"en - English (US)","en-us"},{"es - Spanish","es"},{"fr - French","fr"},
        {"ge - German","de"},{"gu - Gujarati","gu"},{"hi - Hindi","hi"},
        {"it - Italian","it"},{"ja - Japanese","ja"},{"ko - Korean","ko"},
        {"ml - Malayalam","ml"},{"pt - Portuguese","pt"},{"ru - Russian","ru"},
        {"cn - Chinese","cn"}
    };

    public TsAppTest78() {
        super("AI LANGUAGE TRANSLATOR");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setContentPane(new GradientPanel());
        getContentPane().setLayout(new BorderLayout());

        buildTopBar();
        buildIO();
        buildControls();
    }

    // ======== UI SECTIONS ========

    private void buildTopBar() {
        JPanel top = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, new Color(255,140,100),
                        getWidth(),0,new Color(0,190,255));
                g2.setPaint(gp);
                g2.fillRect(0,0,getWidth(),getHeight());
            }
        };
        top.setPreferredSize(new Dimension(0,64));
        top.setLayout(new BoxLayout(top,BoxLayout.X_AXIS));
        top.setBorder(BorderFactory.createEmptyBorder(10,16,10,16));

        JLabel title = new JLabel("AI LANGUAGE TRANSLATOR");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI Semibold", Font.BOLD, 28));

        btnHistory = pillButton("History");
        btnHistory.addActionListener(e -> showHistoryDialog());

        top.add(title);
        top.add(Box.createHorizontalGlue());
        top.add(btnHistory);
        add(top,BorderLayout.NORTH);
    }

    private void buildIO() {
        inputArea = new JTextArea();
        outputArea = new JTextArea();
        outputArea.setEditable(false);

        stylizeTextArea(inputArea,"INPUT TEXT");
        stylizeTextArea(outputArea,"TRANSLATED TEXT");

        JPanel ioPanel = new JPanel(new GridLayout(2,1,16,16));
        ioPanel.setOpaque(false);
        ioPanel.setBorder(BorderFactory.createEmptyBorder(12,16,8,16));
        ioPanel.add(wrapInCard(new JScrollPane(inputArea)));
        ioPanel.add(wrapInCard(new JScrollPane(outputArea)));

        add(ioPanel,BorderLayout.CENTER);
    }

    private void buildControls() {
        String[] translateDisplay = Arrays.stream(TRANSLATE_LANGS)
                .map(x->x[0]).sorted(String.CASE_INSENSITIVE_ORDER)
                .toArray(String[]::new);
        fromLang = new JComboBox<>(translateDisplay);
        toLang = new JComboBox<>(translateDisplay);
        fromLang.setSelectedItem("en - English");
        toLang.setSelectedItem("hi - Hindi");
        styleCombo(fromLang);
        styleCombo(toLang);

        btnSpeak = pillButton("Speak");
        btnSwap = pillButton("Swap");
        btnClear = pillButton("Clear");
        btnTranslate = primaryButton("Translate");

        btnTranslate.addActionListener(e->translateAndSave());
        btnSpeak.addActionListener(e->openSpeakPopup());
        btnSwap.addActionListener(e->{
            Object f = fromLang.getSelectedItem();
            fromLang.setSelectedItem(toLang.getSelectedItem());
            toLang.setSelectedItem(f);
        });
        btnClear.addActionListener(e->{inputArea.setText("");outputArea.setText("");});

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.CENTER,24,8));
        row1.setOpaque(false);
        row1.add(boldLabel("From"));
        row1.add(fromLang);
        row1.add(btnSwap);
        row1.add(boldLabel("To"));
        row1.add(toLang);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.CENTER,32,6));
        row2.setOpaque(false);
        row2.add(btnSpeak);
        row2.add(btnTranslate);
        row2.add(btnClear);

        JPanel wrap = new JPanel();
        wrap.setOpaque(false);
        wrap.setLayout(new BoxLayout(wrap,BoxLayout.Y_AXIS));
        wrap.setBorder(BorderFactory.createEmptyBorder(0,16,16,16));
        wrap.add(wrapInCard(row1));
        wrap.add(Box.createVerticalStrut(10));
        wrap.add(wrapInCard(row2));

        add(wrap,BorderLayout.SOUTH);
    }

    // ======== SPEAK POPUP ========

    private void openSpeakPopup() {
        if (speakDialog!=null && speakDialog.isShowing()) return;

        String[] speakDisplay = Arrays.stream(SPEAK_LANGS)
                .map(a->a[0]).sorted(String.CASE_INSENSITIVE_ORDER).toArray(String[]::new);

        speakDialog = new JDialog(this,"Speak",true);
        speakDialog.setSize(520,260);
        speakDialog.setLocationRelativeTo(this);
        speakDialog.setLayout(new BorderLayout());

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content,BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(16,20,16,20));

        JLabel lbl = new JLabel("Select a language to listen in:");
        lbl.setForeground(new Color(25,120,220));
        lbl.setFont(new Font("Segoe UI",Font.BOLD,16));
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        speakLangCombo = new JComboBox<>(speakDisplay);
        styleCombo(speakLangCombo);
        speakLangCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE,36));

        btnStartListening = primaryButton("Start Listening");
        btnStartListening.setAlignmentX(Component.CENTER_ALIGNMENT);

        speakStatus = new JLabel(" ");
        speakStatus.setForeground(new Color(60,90,120));
        speakStatus.setFont(new Font("Segoe UI",Font.PLAIN,13));
        speakStatus.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnStartListening.addActionListener(e->startListeningOnce());

        content.add(lbl);
        content.add(Box.createVerticalStrut(10));
        content.add(speakLangCombo);
        content.add(Box.createVerticalStrut(14));
        content.add(btnStartListening);
        content.add(Box.createVerticalStrut(8));
        content.add(speakStatus);

        speakDialog.setContentPane(wrapInCard(content));
        speakDialog.setVisible(true);
    }

    // ======== UPDATED LISTENING LOGIC ========

    private void startListeningOnce() {
        btnStartListening.setEnabled(false);
        speakStatus.setText("Loading model...");

        String display = (String) speakLangCombo.getSelectedItem();
        if (display == null) {
            speakStatus.setText("Select a language.");
            btnStartListening.setEnabled(true);
            return;
        }

        String modelKey = null;
        for (String[] pair : SPEAK_LANGS)
            if (pair[0].equalsIgnoreCase(display))
                modelKey = pair[1];
        final String modelKeyFinal = modelKey;

        new Thread(() -> {
            try {
                File root = new File(VOSK_MODELS_ROOT);
                File foundModel = null;
                if (root.exists() && root.isDirectory()) {
                    for (File d : root.listFiles(File::isDirectory)) {
                        String n = d.getName().toLowerCase();
                        boolean chinese = ("cn".equals(modelKeyFinal) && (n.contains("zh") || n.contains("cn")));
                        if (n.contains(modelKeyFinal) || chinese) {
                            foundModel = d;
                            break;
                        }
                    }
                }

                final File match = foundModel;
                if (match == null) {
                    SwingUtilities.invokeLater(() -> speakStatus.setText("No Vosk model found for " + modelKeyFinal));
                    btnStartListening.setEnabled(true);
                    return;
                }

                long startTime = System.currentTimeMillis();
                Thread liveTimer = new Thread(() -> {
                    try {
                        while (voskModelInUse == null) {
                            double elapsed = (System.currentTimeMillis() - startTime) / 1000.0;
                            SwingUtilities.invokeLater(() ->
                                speakStatus.setText(String.format("Loading model... (%.1fs)", elapsed))
                            );
                            Thread.sleep(500);
                        }
                    } catch (InterruptedException ignored) {}
                });
                liveTimer.start();

                try (Model m = new Model(match.getAbsolutePath())) {
                    voskModelInUse = m;
                    SwingUtilities.invokeLater(() -> speakStatus.setText("Initializing..."));
                    String transcript = captureOnceWithModel(m);
                    final String clean = fixUnicodeText(transcript);
                    SwingUtilities.invokeLater(() -> {
                        inputArea.setText(clean);
                        inputArea.setFont(getFontForLanguage(mapSpeakKeyToLang(modelKeyFinal)));
                        speakDialog.dispose();
                    });
                }
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> speakStatus.setText("Error: " + e.getMessage()));
                e.printStackTrace();
            } finally {
                voskModelInUse = null;
                SwingUtilities.invokeLater(() -> btnStartListening.setEnabled(true));
            }
        }).start();
    }

    private String captureOnceWithModel(Model model)throws Exception{
        AudioFormat format=new AudioFormat(16000.0f,16,1,true,false);
        DataLine.Info info=new DataLine.Info(TargetDataLine.class,format);
        if(!AudioSystem.isLineSupported(info))
            throw new RuntimeException("Microphone not supported at 16kHz mono.");
        TargetDataLine line=(TargetDataLine)AudioSystem.getLine(info);
        line.open(format);line.start();
        String transcript="";
        long duration = 6000;
        long start = System.currentTimeMillis();

        // Countdown thread for listening
        new Thread(() -> {
            try {
                for (int i = 6; i > 0; i--) {
                    final int sec = i;
                    SwingUtilities.invokeLater(() -> speakStatus.setText("Listening now... (" + sec + "s)"));
                    Thread.sleep(1000);
                }
                SwingUtilities.invokeLater(() -> speakStatus.setText("Done!"));
            } catch (InterruptedException ignored) {}
        }).start();

        try(Recognizer rec=new Recognizer(model,16000)){
            byte[] buffer=new byte[4096];
            while(System.currentTimeMillis()-start<duration){
                int n=line.read(buffer,0,buffer.length);
                if(n>0&&rec.acceptWaveForm(buffer,n)){
                    JSONObject result=new JSONObject(rec.getResult());
                    String partial=result.optString("text","").trim();
                    if(!partial.isEmpty())transcript=partial;
                }
            }
            JSONObject finalRes=new JSONObject(rec.getFinalResult());
            String finalText=finalRes.optString("text","").trim();
            if(!finalText.isEmpty())transcript=finalText;
        }finally{line.stop();line.close();}
        return transcript;
    }

    // ======== UNICODE FIX ========

    private String fixUnicodeText(String input) {
        if (input == null || input.isEmpty()) return "";
        try {
            String utf8Fixed = java.text.Normalizer.normalize(input, java.text.Normalizer.Form.NFC);
            if (!utf8Fixed.matches(".*[\\p{InDevanagari}\\p{InCJKUnifiedIdeographs}].*")) {
                byte[] bytes = input.getBytes("ISO-8859-1");
                utf8Fixed = new String(bytes, StandardCharsets.UTF_8);
            }
            utf8Fixed = java.text.Normalizer.normalize(utf8Fixed, java.text.Normalizer.Form.NFC);
            utf8Fixed = utf8Fixed.replaceAll("[\\uFFFD\\?]+", "").trim();
            return utf8Fixed;
        } catch (Exception e) {
            return input;
        }
    }

    // ======== TRANSLATION + HISTORY + UI HELPERS ========

    // (Everything below this line remains as in your code — stylizeTextArea, wrapInCard,
    //  buttons, table, etc. — unchanged from your provided version)

    private String mapSpeakKeyToLang(String key){
        if(key==null)return"en";
        if(key.startsWith("en-"))return"en";
        if("cn".equals(key))return"zh";
        if("de".equals(key))return"de";
        return key;
    }

    // ——— Your translation, history, font, and UI methods here are unchanged (identical to code you posted) ———
        // ======== TRANSLATION ========

    private void translateAndSave(){
        String text=inputArea.getText().trim();
        if(text.isEmpty()){JOptionPane.showMessageDialog(this,"Enter text!");return;}
        String from=displayToCode((String)fromLang.getSelectedItem());
        String to=displayToCode((String)toLang.getSelectedItem());
        if(from.equalsIgnoreCase(to)){
            JOptionPane.showMessageDialog(this,"Same language selected.");return;
        }
        if("ge".equalsIgnoreCase(from))from="de";
        if("ge".equalsIgnoreCase(to))to="de";

        final String fromF=from,toF=to,txt=text;
        new Thread(()->{
            try{
                String translated=callGoogleTranslate(txt,fromF,toF);
                SwingUtilities.invokeLater(()->{
                    outputArea.setText(translated);
                    applyLanguageFont(outputArea,toF);
                });
                TesterData.saveTranslation(txt,translated,fromF,toF);
            }catch(Exception ex){
                SwingUtilities.invokeLater(()->JOptionPane.showMessageDialog(this,"Translation failed: "+ex.getMessage()));
            }
        }).start();
    }

    private String callGoogleTranslate(String text,String from,String to)throws Exception{
        String urlStr="https://translate.googleapis.com/translate_a/single?client=gtx&sl="+from+"&tl="+to+"&dt=t&q="+URLEncoder.encode(text,StandardCharsets.UTF_8);
        HttpURLConnection conn=(HttpURLConnection)new URL(urlStr).openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("User-Agent","Mozilla/5.0");
        conn.setRequestProperty("Accept-Charset","UTF-8");
        try(BufferedReader in=new BufferedReader(new InputStreamReader(conn.getInputStream(),StandardCharsets.UTF_8))){
            StringBuilder sb=new StringBuilder();String line;
            while((line=in.readLine())!=null)sb.append(line);
            JSONArray arr=new JSONArray(sb.toString()).getJSONArray(0);
            StringBuilder translated=new StringBuilder();
            for(int i=0;i<arr.length();i++)translated.append(arr.getJSONArray(i).getString(0));
            return translated.toString().trim();
        }finally{conn.disconnect();}
    }

    private String displayToCode(String display){
        if(display==null)return"en";
        for(String[]p:TRANSLATE_LANGS)
            if(p[0].equalsIgnoreCase(display))return p[1];
        return"en";
    }

    // ======== HISTORY ========

    private void showHistoryDialog(){
        java.util.List<String[]> rows=TesterData.getTranslationsGrid();
        if(rows.isEmpty()){JOptionPane.showMessageDialog(this,"No translations yet!");return;}

        Vector<String> cols=new Vector<>(Arrays.asList("ID","Input","Output","From","To","Time"));
        Vector<Vector<String>> data=new Vector<>();
        for(String[]r:rows)data.add(new Vector<>(Arrays.asList(r)));

        JTable table=new JTable(new DefaultTableModel(data,cols)){
            @Override public Component prepareRenderer(javax.swing.table.TableCellRenderer renderer,int row,int column){
                Component c=super.prepareRenderer(renderer,row,column);
                if(c instanceof JLabel label){
                    String src=(String)getValueAt(row,3);
                    String tgt=(String)getValueAt(row,4);
                    if(column==1)label.setFont(getFontForLanguage(src));
                    else if(column==2)label.setFont(getFontForLanguage(tgt));
                    else label.setFont(getFontForLanguage("en"));
                    label.setForeground(new Color(30,35,50));
                }
                return c;
            }
        };
        table.setRowHeight(24);
        table.setBackground(Color.WHITE);
        table.setGridColor(new Color(220,230,240));
        table.setSelectionBackground(new Color(220,245,255));
        table.setAutoCreateRowSorter(true);

        table.addMouseListener(new MouseAdapter(){
            public void mouseClicked(MouseEvent e){
                if(e.getClickCount()==2){
                    int r=table.getSelectedRow();
                    if(r>=0){
                        int modelRow=table.convertRowIndexToModel(r);
                        String inputText=(String)table.getModel().getValueAt(modelRow,1);
                        inputArea.setText(inputText);
                        String fromC=(String)table.getModel().getValueAt(modelRow,3);
                        String toC=(String)table.getModel().getValueAt(modelRow,4);
                        selectDisplayForCode(fromLang,fromC);
                        selectDisplayForCode(toLang,toC);
                        applyLanguageFont(inputArea,fromC);
                    }
                }
            }
        });

        JTableHeader header=table.getTableHeader();
        header.setFont(new Font("Segoe UI Semibold",Font.BOLD,15));
        header.setBackground(new Color(245,250,255));
        header.setForeground(new Color(25,120,220));

        JScrollPane sp=new JScrollPane(table);
        sp.setPreferredSize(new Dimension(880,420));

        JDialog dialog=new JDialog(this,"Translation History",true);
        dialog.getContentPane().add(wrapInCard(sp));
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void selectDisplayForCode(JComboBox<String> combo,String code){
        String target=null;
        for(String[]p:TRANSLATE_LANGS)
            if(p[1].equalsIgnoreCase(code)){target=p[0];break;}
        if(target!=null)combo.setSelectedItem(target);
    }

    // ======== UI HELPERS ========

    private void stylizeTextArea(JTextArea area,String title){
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(getFontForLanguage("en"));
        area.setForeground(new Color(30,35,50));
        area.setBackground(Color.WHITE);
        area.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(220,230,240),1),
                "  "+title+"  ",TitledBorder.CENTER,TitledBorder.TOP,
                new Font("Segoe UI",Font.BOLD,14),new Color(25,120,220)));
    }

    private JPanel wrapInCard(Component c){
        JPanel card=new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230,235,245)),
                BorderFactory.createEmptyBorder(12,12,12,12)));
        card.add(c,BorderLayout.CENTER);
        return card;
    }

    private JLabel boldLabel(String s){
        JLabel l=new JLabel(s+":");
        l.setForeground(new Color(25,120,220));
        l.setFont(new Font("Segoe UI Semibold",Font.BOLD,15));
        return l;
    }

    private void styleCombo(JComboBox<String> c){
        c.setFont(new Font("Segoe UI",Font.PLAIN,15));
        c.setBackground(Color.WHITE);
        c.setForeground(new Color(30,35,50));
        c.setFocusable(false);
        c.setPreferredSize(new Dimension(220,34));
    }

    private JButton pillButton(String text){
        JButton b=new JButton(text);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI",Font.BOLD,14));
        b.setForeground(Color.WHITE);
        b.setBackground(new Color(120,135,255));
        b.setBorder(BorderFactory.createEmptyBorder(8,18,8,18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton primaryButton(String text){
        JButton b=new JButton(text);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI Semibold",Font.BOLD,15));
        b.setForeground(Color.WHITE);
        b.setBackground(new Color(25,120,220));
        b.setBorder(BorderFactory.createEmptyBorder(10,22,10,22));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void applyLanguageFont(JTextArea area,String langCode){
        area.setFont(getFontForLanguage(langCode));
        area.repaint();
    }

    private Font getFontForLanguage(String langCode){
        String lc=langCode==null?"en":langCode.toLowerCase();
        switch(lc){
            case "hi":case "bn":case "gu":case "ta":case "ml":case "te":
                return new Font("Nirmala UI",Font.PLAIN,18);
            case "zh":
                return new Font("Microsoft YaHei UI",Font.PLAIN,18);
            case "ja":
                return new Font("Yu Gothic UI",Font.PLAIN,18);
            case "ko":
                return new Font("Malgun Gothic",Font.PLAIN,18);
            case "ar":
                return new Font("Arial Unicode MS",Font.PLAIN,18);
            default:
                return new Font("Segoe UI",Font.PLAIN,18);
        }
    }

    private static class GradientPanel extends JPanel{
        @Override protected void paintComponent(Graphics g){
            super.paintComponent(g);
            Graphics2D g2=(Graphics2D)g;
            GradientPaint gp=new GradientPaint(0,0,new Color(255,250,245),
                    0,getHeight(),new Color(235,245,255));
            g2.setPaint(gp);
            g2.fillRect(0,0,getWidth(),getHeight());
        }
    }

    public static void main(String[] args){
        TesterData.ensureTable();
        SwingUtilities.invokeLater(()->new TsAppTest78().setVisible(true));
    }
}
