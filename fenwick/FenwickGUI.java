package fenwick;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;

public class FenwickGUI extends JFrame {

    private FenwickTree fenwick = new FenwickTree();
    // UI components
    private JTextField inputArrayField; //поле для ввода пользователем массива
    private JButton buildButton; //кнопка "построить дерево"
    private JButton loadButton, saveButton; //кнопки "загрузить дерево из файла", "сохранить дерево в файл"
    private JTextField updateIndexField, updateDeltaField; //кнопки для операции update (ввод индекса и дельты)
    private JButton updateButton; //кнопка "обновить значение элемента"
    private JTextField queryIndexField, queryLeftField, queryRightField; //кнопки для операции нахождения суммы на отрезке
    private JButton prefixQueryButton, rangeQueryButton; //кнопки для операции нахождения суммы от 0 до index
    private DrawPanel drawPanel; //отображение массивов
    private JLabel statusLabel; //статус программы
    private JLabel resultLabel; // Для отображения результатов операций

    public FenwickGUI() {
        setTitle("Fenwick (Binary Indexed) Tree Visualizer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(new EmptyBorder(8, 8, 8, 8));
        setContentPane(root);

        //верхняя панель
        JPanel top = new JPanel(new BorderLayout(6, 6));
        root.add(top, BorderLayout.NORTH);

        //панель для ввода массива
        JPanel arrPanel = new JPanel(new BorderLayout(6, 6));
        inputArrayField = new JTextField();
        inputArrayField.setToolTipText("Введите массив чисел через пробел, например: 1 2 3 4");
        arrPanel.add(new JLabel("Массив:"), BorderLayout.WEST);
        arrPanel.add(inputArrayField, BorderLayout.CENTER);

        //кнопки для работы с деревом (построить/загрузить/сохранить)
        JPanel arrButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        buildButton = new JButton("Build");
        loadButton = new JButton("Load...");
        saveButton = new JButton("Save...");
        arrButtons.add(buildButton);
        arrButtons.add(loadButton);
        arrButtons.add(saveButton);
        arrPanel.add(arrButtons, BorderLayout.EAST);
        top.add(arrPanel, BorderLayout.NORTH);

        //панель для операций над деревом
        JPanel cq = new JPanel(new GridLayout(1, 3, 8, 0));

        //панель "обновление значения элемента"
        JPanel up = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        up.setBorder(BorderFactory.createTitledBorder("Update"));
        updateIndexField = new JTextField(4);
        updateDeltaField = new JTextField(4);
        updateButton = new JButton("Apply");
        up.add(new JLabel("Index:"));
        up.add(updateIndexField);
        up.add(new JLabel("Delta:"));
        up.add(updateDeltaField);
        up.add(updateButton);
        cq.add(up);

        //панель "вычисление суммы от 0 до index"
        JPanel pQ = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        pQ.setBorder(BorderFactory.createTitledBorder("Prefix sum"));
        queryIndexField = new JTextField(5);
        prefixQueryButton = new JButton("Query");
        pQ.add(new JLabel("Index:"));
        pQ.add(queryIndexField);
        pQ.add(prefixQueryButton);
        cq.add(pQ);

        //панель "нахождение суммы на отрезке"
        JPanel rQ = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        rQ.setBorder(BorderFactory.createTitledBorder("Range sum"));
        queryLeftField = new JTextField(4);
        queryRightField = new JTextField(4);
        rangeQueryButton = new JButton("Query");
        rQ.add(new JLabel("L:"));
        rQ.add(queryLeftField);
        rQ.add(new JLabel("R:"));
        rQ.add(queryRightField);
        rQ.add(rangeQueryButton);
        cq.add(rQ);
        top.add(cq, BorderLayout.SOUTH);

        //панель с визуализацей дерева
        drawPanel = new DrawPanel();
        root.add(drawPanel, BorderLayout.CENTER);

        //панели статуса программы и результата выполнения операций
        JPanel bottomPanel = new JPanel(new BorderLayout());
        statusLabel = new JLabel("Ready");
        resultLabel = new JLabel("Результаты появятся здесь");
        resultLabel.setFont(resultLabel.getFont().deriveFont(Font.BOLD, 14f));
        bottomPanel.add(statusLabel, BorderLayout.WEST);
        bottomPanel.add(resultLabel, BorderLayout.EAST);
        root.add(bottomPanel, BorderLayout.SOUTH);

        //привязка кнопок к методам
        buildButton.addActionListener(e -> onBuild());
        loadButton.addActionListener(e -> onLoad());
        saveButton.addActionListener(e -> onSave());
        updateButton.addActionListener(e -> onUpdate());
        prefixQueryButton.addActionListener(e -> onPrefixQuery());
        rangeQueryButton.addActionListener(e -> onRangeQuery());

        //привязка клавиши enter к методам
        inputArrayField.addActionListener(e -> onBuild());
        queryIndexField.addActionListener(e -> onPrefixQuery());
    }

    private void setStatus(String s) {
        statusLabel.setText(s);
    }

    private void onBuild() { //обрабатывает введенный пользователем массив
        String text = inputArrayField.getText().trim();
        if (text.isEmpty()) {
            setStatus("Введите массив чисел через пробел.");
            return;
        }
        try {
            String[] numbers = text.split("\\s+"); //разбивает введенный текст по одному или нескольким пробелам
            int[] arr = new int[numbers.length];
            int count = 0;
            for (int i = 0; i < numbers.length; i++) {//преобразование строк в числа
                if (numbers[i].isEmpty()) {
                    continue;
                }
                arr[count++] = Integer.parseInt(numbers[i]);
            }
            if (count != arr.length) { //избавляемся от лишних нулей (укорачиваем длину массива, если считали чисел меньше, чем текущая длина)
                int[] tmp = new int[count];
                for (int i = 0; i < count; i++) {
                    tmp[i] = arr[i];
                }
                arr = tmp;
            }
            fenwick.build(arr); //строим дерево
            setStatus("Built tree with size " + fenwick.getSize());
            resultLabel.setText("Результаты появятся здесь"); //правый нижний угол. Указание, что там будут появляться результаты выполнения операций над деревом
            drawPanel.repaint(); //перерисовываем панель, чтобы появилось изображение массивов
        }
        catch (NumberFormatException ex) {
            setStatus("Невалидное число: " + ex.getMessage());
        }
        catch (Exception ex) {
            setStatus("Ошибка: " + ex.getMessage());
        }
    }

    private void onLoad() { //открытие окна для выбора пользователем файла для загрузки оттуда дерева
        JFileChooser fc = new JFileChooser();
        int res = fc.showOpenDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            File f = fc.getSelectedFile();
            try {
                int[] arr = FileStorage.loadFromFile(f);
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < arr.length; i++) {
                    sb.append(arr[i]);
                    if (i < arr.length - 1) sb.append(' ');
                }
                inputArrayField.setText(sb.toString());
                fenwick.build(arr);
                setStatus("Loaded from " + f.getName() + " (" + arr.length + " elements)");
                resultLabel.setText("Результаты появятся здесь");
                drawPanel.repaint();
            }
            catch (Exception ex) {
                setStatus("Не удалось загрузить файл: " + ex.getMessage());
            }
        }
    }

    private void onSave() { //открытие окна для выбора пользователем файла для загрузки туда дерева
        if (fenwick.getSize() == 0) {
            setStatus("Нет массива для сохранения — сначала постройте дерево.");
            return;
        }
        JFileChooser fc = new JFileChooser();
        int res = fc.showSaveDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            File f = fc.getSelectedFile();
            try {
                int[] values = fenwick.getValues();
                FileStorage.saveToFile(f, values);
                setStatus("Сохранено в: " + f.getName());
            }
            catch (Exception ex) {
                setStatus("Ошибка сохранения: " + ex.getMessage());
            }
        }
    }

    private void onUpdate() { //обновление элемента с выбранным индексом
        if (fenwick.getSize() == 0) {
            setStatus("Сначала постройте дерево.");
            return;
        }
        try {
            int idx = Integer.parseInt(updateIndexField.getText().trim());
            int delta = Integer.parseInt(updateDeltaField.getText().trim());
            if (idx < 0 || idx >= fenwick.getSize()) {
                setStatus("Индекс должен быть в диапазоне [0, " + (fenwick.getSize() - 1) + "]");
                return;
            }
            fenwick.update(idx, delta);
            setStatus(String.format("Обновлён индекс %d на %d", idx, delta));
            resultLabel.setText("Текущее значение индекса " + idx + " = " + fenwick.getValues()[idx]);
            drawPanel.repaint();
        }
        catch (NumberFormatException ex) {
            setStatus("Невалидный ввод: " + ex.getMessage());
        }
        catch (Exception ex) {
            setStatus("Ошибка обновления: " + ex.getMessage());
        }
    }

    private void onPrefixQuery() { //значение суммы от 0 до index
        if (fenwick.getSize() == 0) {
            setStatus("Сначала постройте дерево.");
            return;
        }
        try {
            int idx = Integer.parseInt(queryIndexField.getText().trim());
            if (idx < 0 || idx >= fenwick.getSize()) {
                setStatus("Индекс должен быть в диапазоне [0, " + (fenwick.getSize() - 1) + "]");
                return;
            }
            long sum = fenwick.prefixSum(idx);
            resultLabel.setText("Сумма (0.." + idx + ") = " + sum);
        } catch (NumberFormatException ex) {
            setStatus("Невалидный ввод: " + ex.getMessage());
        } catch (Exception ex) {
            setStatus("Ошибка: " + ex.getMessage());
        }
    }

    private void onRangeQuery() { //сумма на отрезке
        if (fenwick.getSize() == 0) {
            setStatus("Сначала постройте дерево.");
            return;
        }
        try {
            int l = Integer.parseInt(queryLeftField.getText().trim());
            int r = Integer.parseInt(queryRightField.getText().trim());
            if (l < 0 || r < 0 || l >= fenwick.getSize() || r >= fenwick.getSize() || l > r) {
                setStatus("Индексы должны быть в диапазоне и L <= R.");
                return;
            }
            long sum = fenwick.rangeSum(l, r);
            resultLabel.setText("Сумма (" + l + ".." + r + ") = " + sum);
        }
        catch (NumberFormatException ex) {
            setStatus("Невалидный ввод: " + ex.getMessage());
        }
        catch (Exception ex) {
            setStatus("Ошибка: " + ex.getMessage());
        }
    }

    private class DrawPanel extends JPanel {
        DrawPanel() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(800, 450));
        }

        @Override
        protected void paintComponent(Graphics g0) { //вызывается, когда нужно перерисовать панель
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (fenwick.getSize() == 0) {
                g.setColor(Color.DARK_GRAY);
                g.drawString("Нет данных. Введите массив и нажмите Build или загрузите из файла.", 20, 20);
                return;
            }

            int[] values = fenwick.getValues(); //получаем значения массивов для визуализации
            int[] tree = fenwick.getTree();

            int width = getWidth();
            //int height = getHeight();
            //рисуем исходный массив (в голубых прямоугольниках)
            int arrY = 20;
            int boxW = Math.max(40, Math.min(80, (width - 40) / Math.max(1, values.length)));
            int boxH = 40;
            int startX = 20;

            g.setFont(g.getFont().deriveFont(Font.PLAIN, 14f));
            for (int i = 0; i < values.length; i++) {
                int x = startX + i * (boxW + 6);
                g.setColor(new Color(220, 235, 255));
                g.fillRect(x, arrY, boxW, boxH);
                g.setColor(Color.BLACK);
                g.drawRect(x, arrY, boxW, boxH);
                drawCenteredString(g, Integer.toString(values[i]), x, arrY, boxW, boxH);
                drawCenteredString(g, Integer.toString(i), x, arrY + boxH + 12, boxW, 12);
            }
            g.setColor(Color.BLACK);
            g.drawString("Array (0-based indices)", 20, arrY - 6);
            //рисуем дерево Фенвика (в желтых)
            int treeTop = arrY + boxH + 50;
            g.drawString("Internal tree[] (1-based)", 20, treeTop - 8);
            //узлы дерева
            int n = fenwick.getSize();
            int nodeW = 60;
            int nodeH = 36;
            int gap = 10;
            int nodesPerRow = Math.max(1, (width - 40) / (nodeW + gap));
            int[] nodeX = new int[n + 1];
            int[] nodeY = new int[n + 1];
            int curX = 20;
            int curY = treeTop;
            int placed = 0;
            for (int i = 1; i <= n; i++) { 
                nodeX[i] = curX;
                nodeY[i] = curY;
                curX += nodeW + gap;
                placed++;
                if (placed >= nodesPerRow) {
                    curX = 20;
                    curY += nodeH + 30;
                    placed = 0;
                }
            }

            g.setStroke(new BasicStroke(1.4f)); //рисуем стрелки - связи дерева
            for (int i = 1; i <= n; i++) {
                int j = i + (i & -i);
                if (j <= n) {
                    int x1 = nodeX[i] + nodeW / 2;
                    int y1 = nodeY[i] + nodeH / 2;
                    int x2 = nodeX[j] + nodeW / 2;
                    int y2 = nodeY[j] + nodeH / 2;
                    g.setColor(Color.LIGHT_GRAY);
                    drawArrow(g, x1, y1, x2, y2);
                }
            }

            for (int i = 1; i <= n; i++) { //рисуем узлы дерева
                int x = nodeX[i];
                int y = nodeY[i];
                g.setColor(new Color(255, 250, 205));
                g.fillRoundRect(x, y, nodeW, nodeH, 12, 12);
                g.setColor(Color.BLACK);
                g.drawRoundRect(x, y, nodeW, nodeH, 12, 12);
                drawCenteredString(g, "i=" + i, x, y, nodeW / 2, nodeH / 2);
                drawCenteredString(g, Integer.toString(tree[i]), x + nodeW / 2, y, nodeW / 2, nodeH / 2);
            }

            // int legendY = curY + nodeH + 20;
            // g.setColor(Color.BLACK);
            // g.drawString("Legend: array values (top). tree[] nodes show sums of ranges. Arrow points to parent accumulation.", 20, legendY);
        }

        private void drawCenteredString(Graphics2D g, String text, int x, int y, int w, int h) { //рисует текст по центру прямоугольника
            FontMetrics fm = g.getFontMetrics();
            int tx = x + (w - fm.stringWidth(text)) / 2;
            int ty = y + ((h - fm.getHeight()) / 2) + fm.getAscent();
            g.setColor(Color.BLACK);
            g.drawString(text, tx, ty);
        }

        private void drawArrow(Graphics2D g, int x1, int y1, int x2, int y2) { //рисует линию со стрелкой от одного узла к другому
            g.drawLine(x1, y1, x2, y2);
            double phi = Math.toRadians(20);
            int barb = 8;
            double dy = y2 - y1;
            double dx = x2 - x1;
            double theta = Math.atan2(dy, dx);
            double x, y;
            x = x2 - barb * Math.cos(theta + phi);
            y = y2 - barb * Math.sin(theta + phi);
            g.drawLine(x2, y2, (int) x, (int) y);
            x = x2 - barb * Math.cos(theta - phi);
            y = y2 - barb * Math.sin(theta - phi);
            g.drawLine(x2, y2, (int) x, (int) y);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            FenwickGUI app = new FenwickGUI();
            app.setVisible(true);
        });
    }
}