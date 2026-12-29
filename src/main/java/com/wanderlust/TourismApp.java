package com.wanderlust;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.List;

/** Desktop Tourism Management application migrated from the supplied Tkinter project. */
public final class TourismApp {
    private static final Color NAVY = new Color(26, 47, 67);
    private static final Color TEAL = new Color(33, 150, 145);
    private static final Color PALE = new Color(242, 248, 248);
    private static final String[] COUNTRIES = {
        "Alaska", "Argentina", "Austria", "Bahamas", "Bali", "Belgium", "Boston", "Brazil", "Brisbane", "California", "Canada", "Chicago", "Chile", "China", "Colombia", "Costa Rica", "Croatia", "Cuba", "Washington DC", "Denmark", "Dubai", "Ecuador", "Egypt", "England", "Ethiopia", "Fiji", "France", "Germany", "Gold Coast", "Greece", "Hawaii", "Hong Kong", "India", "Indonesia", "Iran", "Israel", "Italy", "Japan", "Kenya", "Kuwait", "London", "Las Vegas", "Madagascar", "Malaysia", "Maldives", "Mauritius", "Melbourne", "Mexico", "Miami", "Morocco", "Nepal", "Netherlands", "New York", "New Zealand", "Oman", "Peru", "Portugal", "Qatar", "San Diego", "Saudi Arabia", "Singapore", "South Korea", "Spain", "Sweden", "Switzerland", "Sydney", "Tanzania", "Thailand", "Turkey", "Uganda", "Vietnam", "Zambia", "Zimbabwe"
    };
    private static final Map<String, String> TABLES = buildTableMap();
    private static final Map<String, Double> INR_PER_UNIT = Map.ofEntries(
        Map.entry("Indian Rupee (INR)", 1.0), Map.entry("US Dollar (USD)", 83.27),
        Map.entry("Euro (EUR)", 90.2), Map.entry("British Pound (GBP)", 105.3),
        Map.entry("Japanese Yen (JPY)", 0.56), Map.entry("Singapore Dollar (SGD)", 61.77),
        Map.entry("Australian Dollar (AUD)", 54.5), Map.entry("Canadian Dollar (CAD)", 61.1),
        Map.entry("Swiss Franc (CHF)", 91.21), Map.entry("Thai Baht (THB)", 2.29),
        Map.entry("Malaysian Ringgit (MYR)", 17.73), Map.entry("South Korean Won (KRW)", 0.061)
    );

    private final JFrame frame = new JFrame("Wanderlust Adventures — Tourism Management");
    private final DatabaseService database = new DatabaseService();
    private JComboBox<String> countryCombo;
    private JTable placesTable;
    private JTable seasonsTable;
    private JLabel databaseStatus;
    private JTextField mapDestination;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TourismApp().showLogin());
    }

    private void showLogin() {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) { }
        JFrame login = new JFrame("Sign In — Tourism Management");
        login.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        login.setSize(480, 340);
        login.setLocationRelativeTo(null);
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(24, 32, 24, 32));
        panel.setBackground(PALE);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8); c.fill = GridBagConstraints.HORIZONTAL;
        JLabel title = new JLabel("Wanderlust Adventures", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 24)); title.setForeground(NAVY);
        c.gridx=0; c.gridy=0; c.gridwidth=2; panel.add(title,c);
        c.gridwidth=1; c.gridy=1; c.gridx=0; panel.add(new JLabel("Username"),c);
        JTextField username = new JTextField(18); c.gridx=1; panel.add(username,c);
        c.gridy=2; c.gridx=0; panel.add(new JLabel("Password"),c);
        JPasswordField password = new JPasswordField(18); c.gridx=1; panel.add(password,c);
        JLabel hint = new JLabel("Demo login: praya / maya", SwingConstants.CENTER);
        hint.setForeground(Color.DARK_GRAY); c.gridy=3; c.gridx=0; c.gridwidth=2; panel.add(hint,c);
        JButton signIn = new JButton("Sign In"); styleButton(signIn);
        c.gridy=4; panel.add(signIn,c);
        signIn.addActionListener(e -> {
            // The supplied Python source uses these hard-coded credentials. Replace for real deployment.
            if ("praya".equals(username.getText().trim()) && "maya".equals(new String(password.getPassword()))) {
                login.dispose(); buildMainWindow();
            } else {
                JOptionPane.showMessageDialog(login, "Invalid username or password.", "Sign in failed", JOptionPane.ERROR_MESSAGE);
                password.setText("");
            }
        });
        password.addActionListener(e -> signIn.doClick());
        login.setContentPane(panel); login.setVisible(true);
    }

    private void buildMainWindow() {
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(1000, 680)); frame.setSize(1180, 780); frame.setLocationRelativeTo(null);
        JPanel root = new JPanel(new BorderLayout()); root.setBackground(PALE);
        JPanel header = new JPanel(new BorderLayout()); header.setBackground(NAVY); header.setBorder(new EmptyBorder(16, 22, 16, 22));
        JLabel brand = new JLabel("WANDERLUST ADVENTURES"); brand.setForeground(Color.WHITE); brand.setFont(new Font("SansSerif", Font.BOLD, 23));
        JLabel date = new JLabel(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy")) + "   •   " + LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a")));
        date.setForeground(Color.WHITE); header.add(brand, BorderLayout.WEST); header.add(date, BorderLayout.EAST);
        JTabbedPane tabs = new JTabbedPane(); tabs.setFont(new Font("SansSerif", Font.BOLD, 14));
        tabs.addTab("Destinations", destinationPanel());
        tabs.addTab("Travel Packages", packagesPanel());
        tabs.addTab("Map", mapPanel());
        tabs.addTab("Currency", currencyPanel());
        tabs.addTab("World Time", timePanel());
        tabs.addTab("Translator", translatorPanel());
        root.add(header, BorderLayout.NORTH); root.add(tabs, BorderLayout.CENTER);
        JLabel footer = new JLabel("  Tourism Management  |  Java Swing + MySQL 8.0", SwingConstants.LEFT);
        footer.setBorder(new EmptyBorder(8, 12, 8, 12)); footer.setForeground(NAVY); root.add(footer, BorderLayout.SOUTH);
        frame.setContentPane(root); frame.setVisible(true);
        refreshDestinationData();
    }

    private JPanel destinationPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(new EmptyBorder(18, 18, 18, 18));
        panel.setBackground(PALE);

        CardLayout cardLayout = new CardLayout();
        JPanel screens = new JPanel(cardLayout);
        screens.setBackground(PALE);

        // Keep this combo as the selected-location holder used by refreshDestinationData().
        // It is intentionally not displayed because locations are selected using cards/buttons.
        countryCombo = new JComboBox<>(COUNTRIES);

        placesTable = new JTable(new DefaultTableModel(
                new Object[]{"Place to visit", "Admission fee"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        seasonsTable = new JTable(new DefaultTableModel(
                new Object[]{"Season", "Timing"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        styleTable(placesTable);
        styleTable(seasonsTable);

        databaseStatus = new JLabel("Choose a continent to explore destinations.");
        databaseStatus.setForeground(NAVY);

        // SCREEN 1: continent cards
        JPanel continentScreen = new JPanel(new BorderLayout(12, 12));
        continentScreen.setBackground(PALE);
        JLabel continentHeading = new JLabel("Explore the World", SwingConstants.CENTER);
        continentHeading.setFont(new Font("SansSerif", Font.BOLD, 26));
        continentHeading.setForeground(NAVY);
        JLabel continentSubtitle = new JLabel(
                "Choose a continent to discover countries and destinations.",
                SwingConstants.CENTER);
        continentSubtitle.setForeground(new Color(75, 90, 105));
        JPanel continentHeader = new JPanel(new GridLayout(2, 1, 4, 4));
        continentHeader.setOpaque(false);
        continentHeader.add(continentHeading);
        continentHeader.add(continentSubtitle);

        JPanel continentGrid = new JPanel(new GridLayout(0, 3, 14, 14));
        continentGrid.setBorder(new EmptyBorder(22, 18, 22, 18));
        continentGrid.setBackground(PALE);

        // Every entry below is a key from the existing COUNTRIES/TABLES data.
        Map<String, List<String>> continentLocations = new LinkedHashMap<>();
        continentLocations.put("Europe", Arrays.asList(
                "Austria", "Belgium", "Croatia", "Denmark", "England", "France",
                "Germany", "Greece", "Italy", "London", "Netherlands", "Portugal",
                "Spain", "Sweden", "Switzerland"));
        continentLocations.put("Asia", Arrays.asList(
                "Bali", "China", "Hong Kong", "India", "Indonesia", "Japan",
                "Malaysia", "Maldives", "Nepal", "Singapore", "South Korea",
                "Thailand", "Vietnam"));
        continentLocations.put("North America", Arrays.asList(
                "Alaska", "Bahamas", "Boston", "California", "Canada", "Chicago",
                "Costa Rica", "Cuba", "Hawaii", "Las Vegas", "Mexico", "Miami",
                "New York", "San Diego", "Washington DC"));
        continentLocations.put("South America", Arrays.asList(
                "Argentina", "Brazil", "Chile", "Colombia", "Ecuador", "Peru"));
        continentLocations.put("Africa", Arrays.asList(
                "Egypt", "Ethiopia", "Kenya", "Madagascar", "Mauritius", "Morocco",
                "Tanzania", "Uganda", "Zambia", "Zimbabwe"));
        continentLocations.put("Australia & Oceania", Arrays.asList(
                "Brisbane", "Fiji", "Gold Coast", "Melbourne", "New Zealand", "Sydney"));
        continentLocations.put("Middle East", Arrays.asList(
                "Dubai", "Iran", "Israel", "Kuwait", "Oman", "Qatar", "Saudi Arabia",
                "Turkey"));

        JPanel locationScreen = new JPanel(new BorderLayout(12, 12));
        locationScreen.setBackground(PALE);
        locationScreen.setBorder(new EmptyBorder(8, 8, 8, 8));
        JLabel locationHeading = new JLabel("Choose a destination");
        locationHeading.setFont(new Font("SansSerif", Font.BOLD, 23));
        locationHeading.setForeground(NAVY);
        JPanel locationHeader = new JPanel(new BorderLayout(8, 8));
        locationHeader.setOpaque(false);
        JButton backToContinents = new JButton("← All Continents");
        styleButton(backToContinents);
        locationHeader.add(backToContinents, BorderLayout.WEST);
        locationHeader.add(locationHeading, BorderLayout.CENTER);
        JPanel locationGrid = new JPanel(new GridLayout(0, 3, 12, 12));
        locationGrid.setBackground(PALE);
        locationGrid.setBorder(new EmptyBorder(18, 8, 18, 8));
        JScrollPane locationScroll = new JScrollPane(locationGrid);
        locationScroll.setBorder(null);

        // SCREEN 3: database details
        JPanel detailsScreen = new JPanel(new BorderLayout(12, 12));
        detailsScreen.setBackground(PALE);
        detailsScreen.setBorder(new EmptyBorder(8, 8, 8, 8));
        JLabel detailsHeading = new JLabel("Destination Details");
        detailsHeading.setFont(new Font("SansSerif", Font.BOLD, 23));
        detailsHeading.setForeground(NAVY);
        JButton backToLocations = new JButton("← Destinations");
        styleButton(backToLocations);
        JPanel detailsHeader = new JPanel(new BorderLayout(10, 8));
        detailsHeader.setOpaque(false);
        detailsHeader.add(backToLocations, BorderLayout.WEST);
        detailsHeader.add(detailsHeading, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                titled("Places to visit and admission fees", new JScrollPane(placesTable)),
                titled("Seasonal information", new JScrollPane(seasonsTable)));
        split.setResizeWeight(0.62);
        split.setBorder(null);
        JPanel detailsTop = new JPanel(new BorderLayout(8, 8));
        detailsTop.setOpaque(false);
        detailsTop.add(detailsHeader, BorderLayout.NORTH);
        detailsTop.add(databaseStatus, BorderLayout.SOUTH);
        detailsScreen.add(detailsTop, BorderLayout.NORTH);
        detailsScreen.add(split, BorderLayout.CENTER);

        for (Map.Entry<String, List<String>> entry : continentLocations.entrySet()) {
            String continent = entry.getKey();
            JButton continentButton = new JButton(
                    "<html><center><b>" + continent + "</b><br><br>Explore destinations</center></html>");
            continentButton.setFont(new Font("SansSerif", Font.BOLD, 16));
            continentButton.setBackground(Color.WHITE);
            continentButton.setForeground(NAVY);
            continentButton.setFocusPainted(false);
            continentButton.setOpaque(true);
            continentButton.setContentAreaFilled(true);
            continentButton.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(TEAL, 2),
                    new EmptyBorder(22, 12, 22, 12)));
            continentButton.setUI(new javax.swing.plaf.basic.BasicButtonUI());
            continentButton.addActionListener(event -> {
                locationHeading.setText(continent + " — Choose a Location");
                locationGrid.removeAll();
                for (String location : entry.getValue()) {
                    if (!TABLES.containsKey(location)) {
                        continue;
                    }
                    JButton locationButton = new JButton(location);
                    styleButton(locationButton);
                    locationButton.setPreferredSize(new Dimension(180, 48));
                    locationButton.addActionListener(locationEvent -> {
                        countryCombo.setSelectedItem(location);
                        detailsHeading.setText(location + " — Details");
                        refreshDestinationData();
                        cardLayout.show(screens, "details");
                    });
                    locationGrid.add(locationButton);
                }
                locationGrid.revalidate();
                locationGrid.repaint();
                cardLayout.show(screens, "locations");
            });
            continentGrid.add(continentButton);
        }

        backToContinents.addActionListener(event -> cardLayout.show(screens, "continents"));
        backToLocations.addActionListener(event -> cardLayout.show(screens, "locations"));

        continentScreen.add(continentHeader, BorderLayout.NORTH);
        continentScreen.add(new JScrollPane(continentGrid), BorderLayout.CENTER);
        locationScreen.add(locationHeader, BorderLayout.NORTH);
        locationScreen.add(locationScroll, BorderLayout.CENTER);
        locationScreen.add(new JLabel("Select a location to see places, fees, and seasonal information."),
                BorderLayout.SOUTH);

        screens.add(continentScreen, "continents");
        screens.add(locationScreen, "locations");
        screens.add(detailsScreen, "details");
        cardLayout.show(screens, "continents");
        panel.add(screens, BorderLayout.CENTER);
        return panel;
    }

    private void refreshDestinationData() {
        if (countryCombo == null) return;
        String country = (String) countryCombo.getSelectedItem(); if (country == null) return;
        String table = TABLES.get(country);
        DefaultTableModel pm = (DefaultTableModel) placesTable.getModel(); pm.setRowCount(0);
        DefaultTableModel sm = (DefaultTableModel) seasonsTable.getModel(); sm.setRowCount(0);
        if (table == null) {
            databaseStatus.setText("No database table is mapped for " + country + ".");
            databaseStatus.setForeground(new Color(160, 45, 35));
            pm.addRow(new Object[]{"No destination data mapping", country});
            sm.addRow(new Object[]{"Setup required", "Check buildTableMap() and the database tables."});
            return;
        }
        try {
            List<String[]> places = database.readRows("places", table, "Place", "Fee");
            List<String[]> seasons = database.readRows("seasons", table, "season", "timing");
            for (String[] row : places) pm.addRow(row);
            for (String[] row : seasons) sm.addRow(row);
            databaseStatus.setText("Connected • " + places.size() + " places • " + seasons.size() + " seasonal records");
            databaseStatus.setForeground(new Color(20,120,65));
        } catch (SQLException ex) {
            databaseStatus.setText("Database unavailable — see README setup steps."); databaseStatus.setForeground(new Color(160,45,35));
            pm.addRow(new Object[]{"Could not load data", ex.getMessage()});
            sm.addRow(new Object[]{"Check MySQL", "Import both SQL dumps and configure DB credentials."});
        }
    }

    private JPanel packagesPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(new EmptyBorder(18, 18, 18, 18));
        panel.setBackground(PALE);
        CardLayout cardLayout = new CardLayout();
        JPanel screens = new JPanel(cardLayout);

        JPanel regionScreen = new JPanel(new BorderLayout(12, 12));
        regionScreen.setBackground(PALE);
        JLabel heading = new JLabel("Explore Travel Packages", SwingConstants.CENTER);
        heading.setFont(new Font("SansSerif", Font.BOLD, 24));
        heading.setForeground(NAVY);
        JPanel regionGrid = new JPanel(new GridLayout(0, 3, 15, 15));
        regionGrid.setBorder(new EmptyBorder(25, 20, 25, 20));
        regionGrid.setBackground(PALE);
        regionScreen.add(heading, BorderLayout.NORTH);
        regionScreen.add(new JScrollPane(regionGrid), BorderLayout.CENTER);

        JPanel packageScreen = new JPanel(new BorderLayout(10, 10));
        packageScreen.setBackground(PALE);
        packageScreen.setBorder(new EmptyBorder(12, 12, 12, 12));
        JLabel regionTitle = new JLabel("Select a package");
        regionTitle.setFont(new Font("SansSerif", Font.BOLD, 21));
        regionTitle.setForeground(NAVY);

        String[] columns = {"Package ID", "Package Name", "Days", "Nights", "Destinations", "Min Price", "Max Price", "Currency"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(model);
        styleTable(table);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] widths = {80, 220, 65, 70, 300, 120, 120, 80};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        filterPanel.setBackground(new Color(238, 242, 255));
        filterPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(TEAL, 1), new EmptyBorder(8, 8, 8, 8)));
        JTextField searchField = new JTextField(12);
        JComboBox<String> durationFilter = new JComboBox<>(new String[]{"All Durations", "5 Days", "7 Days", "8 Days", "10 Days"});
        JTextField minPriceField = new JTextField(5);
        JTextField maxPriceField = new JTextField(5);
        JButton applyFilterButton = new JButton("Apply Filters");
        applyFilterButton.setBackground(new Color(35, 45, 85)); applyFilterButton.setForeground(Color.WHITE);
        applyFilterButton.setFont(new Font("SansSerif", Font.BOLD, 13)); applyFilterButton.setOpaque(true);
        applyFilterButton.setFocusPainted(false); applyFilterButton.setContentAreaFilled(true);
        applyFilterButton.setBorder(BorderFactory.createLineBorder(new Color(35, 45, 85), 2));
        applyFilterButton.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        JButton clearFilterButton = new JButton("Clear Filters");
        clearFilterButton.setBackground(new Color(45, 190, 180)); clearFilterButton.setForeground(new Color(25, 35, 65));
        clearFilterButton.setFont(new Font("SansSerif", Font.BOLD, 13)); clearFilterButton.setOpaque(true);
        clearFilterButton.setFocusPainted(false); clearFilterButton.setContentAreaFilled(true);
        clearFilterButton.setBorder(BorderFactory.createLineBorder(new Color(45, 190, 180), 2));
        for (JLabel label : new JLabel[]{new JLabel("Search:"), new JLabel("Duration:"), new JLabel("Min Price:"), new JLabel("Max Price:")}) {
            label.setForeground(NAVY); label.setFont(new Font("SansSerif", Font.BOLD, 13)); filterPanel.add(label);
            if (label.getText().equals("Search:")) filterPanel.add(searchField);
            else if (label.getText().equals("Duration:")) filterPanel.add(durationFilter);
            else if (label.getText().equals("Min Price:")) filterPanel.add(minPriceField);
            else filterPanel.add(maxPriceField);
        }
        filterPanel.add(applyFilterButton); filterPanel.add(clearFilterButton);
        searchField.setToolTipText("Search package or destination");
        minPriceField.setToolTipText("Minimum price"); maxPriceField.setToolTipText("Maximum price");

        JLabel status = new JLabel("Loading packages...");
        List<String[]> allPackages = new ArrayList<>();
        try { allPackages.addAll(database.readTravelPackages()); status.setText("Loaded " + allPackages.size() + " packages."); }
        catch (SQLException ex) { status.setText("Could not load packages: " + ex.getMessage()); }

        Runnable showAllPackages = () -> {
            model.setRowCount(0); for (String[] pkg : allPackages) model.addRow(pkg);
            sorter.setRowFilter(null); regionTitle.setText("All Travel Packages");
            status.setText("Showing " + allPackages.size() + " packages."); cardLayout.show(screens, "packages");
        };
        String[][] regions = {{"Europe", "EUROPE"}, {"Asia", "ASIA"}, {"North America", "NORTH"}, {"Australia & Oceania", "AUS"}, {"South America", "SOUTH"}, {"Africa", "AFRICA"}, {"Middle East (Arab)", "ARAB"}};
        for (String[] region : regions) {
            JButton regionButton = new JButton("<html><center><b>" + region[0] + "</b><br><br>View Packages</center></html>");
            regionButton.setFont(new Font("SansSerif", Font.BOLD, 16));
            regionButton.setBackground(Color.WHITE);
            regionButton.setForeground(NAVY);
            regionButton.setFocusPainted(false);
            regionButton.setOpaque(true);
            regionButton.setContentAreaFilled(true);
            regionButton.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(TEAL, 2),
                    new EmptyBorder(20, 12, 20, 12)));
            regionButton.setUI(new javax.swing.plaf.basic.BasicButtonUI());
            regionButton.addActionListener(e -> {
                model.setRowCount(0); sorter.setRowFilter(null); String selectedRegion = region[1];
                for (String[] pkg : allPackages) {
                    String name = pkg[1].toUpperCase(Locale.ROOT);
                    boolean matches = switch (selectedRegion) {
                        case "EUROPE" -> name.contains("EUROPE");
                        case "ASIA" -> name.contains("ASIA");
                        case "NORTH" -> name.contains("NORTH AMERICA");
                        case "AUS" -> name.contains("AUSTRALIA") || name.contains("OCEANIA");
                        case "SOUTH" -> name.contains("SOUTH AMERICA");
                        case "AFRICA" -> name.contains("AFRICA");
                        case "ARAB" -> name.contains("ARAB") || name.contains("MIDDLE EAST");
                        default -> false;
                    };
                    if (matches) model.addRow(pkg);
                }
                regionTitle.setText(region[0] + " Packages"); status.setText("Showing " + model.getRowCount() + " packages for " + region[0] + ".");
                cardLayout.show(screens, "packages");
            });
            regionGrid.add(regionButton);
        }

        applyFilterButton.addActionListener(e -> {
            try {
                String search = searchField.getText().trim().toLowerCase(Locale.ROOT);
                String duration = (String) durationFilter.getSelectedItem();
                String minText = minPriceField.getText().trim(), maxText = maxPriceField.getText().trim();
                double min = minText.isEmpty() ? 0 : Double.parseDouble(minText);
                double max = maxText.isEmpty() ? Double.MAX_VALUE : Double.parseDouble(maxText);
                if (min < 0 || max < 0 || min > max) { JOptionPane.showMessageDialog(panel, "Please enter a valid price range."); return; }
                RowFilter<DefaultTableModel, Integer> filter = new RowFilter<>() {
                    @Override public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                        String name = entry.getStringValue(1).toLowerCase(Locale.ROOT);
                        String destinations = entry.getStringValue(4).toLowerCase(Locale.ROOT);
                        boolean textMatch = search.isEmpty() || name.contains(search) || destinations.contains(search);
                        boolean durationMatch = "All Durations".equals(duration) || entry.getStringValue(2).equals(duration.split(" ")[0]);
                        double packageMin = Double.parseDouble(entry.getStringValue(5));
                        double packageMax = Double.parseDouble(entry.getStringValue(6));
                        return textMatch && durationMatch && packageMax >= min && packageMin <= max;
                    }
                };
                sorter.setRowFilter(filter);
                status.setText("Showing " + table.getRowCount() + " matching packages.");
            } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(panel, "Please enter valid numeric values for the price."); }
        });
        clearFilterButton.addActionListener(e -> {
            searchField.setText(""); durationFilter.setSelectedIndex(0); minPriceField.setText(""); maxPriceField.setText(""); sorter.setRowFilter(null);
            status.setText("Showing " + table.getRowCount() + " packages.");
        });

        JButton backButton = new JButton("← Back to Regions");
        JButton allPackagesButton = new JButton("View All Packages");
        JButton viewItineraryButton = new JButton("View Itinerary");
        styleButton(backButton); styleButton(allPackagesButton); styleButton(viewItineraryButton);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT)); buttons.setOpaque(false);
        buttons.add(backButton); buttons.add(allPackagesButton); buttons.add(viewItineraryButton);
        JPanel packageTop = new JPanel(new BorderLayout(8, 8)); packageTop.setOpaque(false);
        packageTop.add(regionTitle, BorderLayout.NORTH); packageTop.add(buttons, BorderLayout.CENTER);
        JPanel packageNorth = new JPanel(new BorderLayout(8, 8)); packageNorth.setOpaque(false);
        packageNorth.add(packageTop, BorderLayout.NORTH); packageNorth.add(filterPanel, BorderLayout.SOUTH);
        packageScreen.add(packageNorth, BorderLayout.NORTH); packageScreen.add(new JScrollPane(table), BorderLayout.CENTER); packageScreen.add(status, BorderLayout.SOUTH);
        backButton.addActionListener(e -> { sorter.setRowFilter(null); cardLayout.show(screens, "regions"); });
        allPackagesButton.addActionListener(e -> showAllPackages.run());
        viewItineraryButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow < 0) { JOptionPane.showMessageDialog(panel, "Please select a package first."); return; }
            int row = table.convertRowIndexToModel(selectedRow);
            int packageId = Integer.parseInt(model.getValueAt(row, 0).toString());
            try {
                List<String[]> days = database.readPackageItinerary(packageId);
                JTextArea text = new JTextArea(); text.setEditable(false); text.setLineWrap(true); text.setWrapStyleWord(true);
                text.setFont(new Font("SansSerif", Font.PLAIN, 15)); text.setMargin(new Insets(12, 12, 12, 12));
                StringBuilder content = new StringBuilder().append(model.getValueAt(row, 1)).append("\n\n");
                for (String[] day : days) {
                    content.append("Day ").append(day[0]);
                    if (day[1] != null && !day[1].isBlank()) content.append(": ").append(day[1]);
                    content.append("\n");
                    if (day[2] != null && !day[2].isBlank()) content.append(day[2]);
                    content.append("\n\n");
                }
                content.append("Total Cost (per person): ").append(model.getValueAt(row, 5)).append(" to ")
                        .append(model.getValueAt(row, 6)).append(" ").append(model.getValueAt(row, 7));
                text.setText(content.toString()); text.setCaretPosition(0);
                JScrollPane scroll = new JScrollPane(text); scroll.setPreferredSize(new Dimension(750, 500));
                JOptionPane.showMessageDialog(panel, scroll, "Package Itinerary", JOptionPane.PLAIN_MESSAGE);
            } catch (SQLException ex) { JOptionPane.showMessageDialog(panel, ex.getMessage(), "Itinerary Error", JOptionPane.ERROR_MESSAGE); }
        });
        screens.add(regionScreen, "regions"); screens.add(packageScreen, "packages");
        panel.add(screens, BorderLayout.CENTER);
        return panel;
    }

    private String packageDescription(String region) {
        return switch(region) {
            case "Europe" -> "EUROPE PACKAGES\n\nThe original Python application includes selectable multi-day itineraries for Europe.\n\nSample itinerary themes include France, Italy, Switzerland, Greece, Spain and Germany. Package durations and prices are static descriptions in the source and should be reconfirmed before travel.\n\nUse Destinations to view admission-fee and seasonal data from MySQL.";
            case "Asia" -> "ASIA PACKAGES\n\nThe original application includes regional package descriptions for Asian destinations, including China, Japan, India, Vietnam, Malaysia, Singapore, Indonesia, Thailand, Maldives, South Korea, Nepal, Hong Kong and Bali.\n\nItinerary content and prices are static project data, not live offers.";
            case "Africa" -> "AFRICA PACKAGES\n\nRegional package descriptions cover destinations such as Kenya, Tanzania, Uganda, Morocco, Madagascar, Zambia, Zimbabwe, Egypt, Ethiopia and Mauritius.\n\nThe application does not book travel or verify current availability.";
            case "North America" -> "NORTH AMERICA PACKAGES\n\nThe original source includes destination pages and package descriptions associated with the United States, Canada, Mexico, Costa Rica, Cuba and the Bahamas.";
            case "South America" -> "SOUTH AMERICA PACKAGES\n\nThe original source includes destination pages and regional itineraries for Brazil, Chile, Argentina, Colombia, Ecuador and Peru.";
            case "Australia & Oceania" -> "AUSTRALIA & OCEANIA PACKAGES\n\nThe original source includes Australia, Sydney, Melbourne, Brisbane, Gold Coast, New Zealand and Fiji destination information.";
            default -> "ARAB COUNTRIES\n\nThe original source contains destination information for selected countries and cities in the Middle East, with regional itinerary descriptions.";
        };
    }

    private JPanel mapPanel() {
        JPanel panel = new JPanel(new GridBagLayout()); panel.setBackground(PALE); GridBagConstraints c = new GridBagConstraints(); c.insets = new Insets(10,10,10,10); c.fill=GridBagConstraints.HORIZONTAL;
        JLabel title = new JLabel("Open a destination on an online map",SwingConstants.CENTER); title.setFont(new Font("SansSerif",Font.BOLD,22));
        mapDestination = new JTextField("Paris, France",28); JButton open = new JButton("Open map in browser"); styleButton(open);
        JLabel note = new JLabel("Requires an internet connection and a default browser. No map API key is needed.");
        c.gridx=0;c.gridy=0;c.gridwidth=2;panel.add(title,c); c.gridy=1;c.gridwidth=1;panel.add(new JLabel("Place or city:"),c);c.gridx=1;panel.add(mapDestination,c);c.gridx=0;c.gridy=2;c.gridwidth=2;panel.add(open,c);c.gridy=3;panel.add(note,c);
        open.addActionListener(e -> openBrowser("https://www.openstreetmap.org/search?query="+encode(mapDestination.getText().trim()), "Could not open the default browser."));
        return panel;
    }

    private JPanel currencyPanel() {
        JPanel panel = new JPanel(new GridBagLayout()); panel.setBackground(PALE); GridBagConstraints c = new GridBagConstraints(); c.insets=new Insets(10,10,10,10); c.anchor=GridBagConstraints.WEST;
        JTextField amount = new JTextField("100",15); JComboBox<String> base = new JComboBox<>(INR_PER_UNIT.keySet().toArray(String[]::new)); JComboBox<String> target = new JComboBox<>(INR_PER_UNIT.keySet().toArray(String[]::new));
        base.setSelectedItem("Indian Rupee (INR)"); target.setSelectedItem("US Dollar (USD)"); JLabel result = new JLabel("Converted amount will appear here."); result.setFont(new Font("SansSerif",Font.BOLD,18));
        JLabel title = new JLabel("Currency Converter"); title.setFont(new Font("SansSerif",Font.BOLD,22));
        JButton convert = new JButton("Convert"); styleButton(convert);
        c.gridx=0;c.gridy=0;c.gridwidth=2;panel.add(title,c); c.gridwidth=1;c.gridy=1;panel.add(new JLabel("Amount:"),c);c.gridx=1;panel.add(amount,c);c.gridx=0;c.gridy=2;panel.add(new JLabel("From:"),c);c.gridx=1;panel.add(base,c);c.gridx=0;c.gridy=3;panel.add(new JLabel("To:"),c);c.gridx=1;panel.add(target,c);c.gridx=0;c.gridy=4;c.gridwidth=2;panel.add(convert,c);c.gridy=5;panel.add(result,c);
        JLabel warning = new JLabel("Rates are illustrative static values carried over from the original project, not live market rates."); warning.setForeground(new Color(145,75,15));c.gridy=6;panel.add(warning,c);
        convert.addActionListener(e -> { try { double a=Double.parseDouble(amount.getText().trim()); if(a<0) throw new NumberFormatException(); String b=(String)base.getSelectedItem(),t=(String)target.getSelectedItem(); double v=convertCurrency(a,INR_PER_UNIT.get(b),INR_PER_UNIT.get(t)); result.setText(String.format(Locale.US,"%.2f %s",v,t.substring(t.lastIndexOf('(')+1,t.length()-1))); } catch(NumberFormatException ex){ JOptionPane.showMessageDialog(panel,"Enter a valid non-negative amount.","Invalid amount",JOptionPane.WARNING_MESSAGE); } });
        return panel;
    }

    private JPanel timePanel() {
        JPanel panel = new JPanel(new GridBagLayout()); panel.setBackground(PALE); GridBagConstraints c=new GridBagConstraints(); c.insets=new Insets(9,9,9,9);c.anchor=GridBagConstraints.WEST;
        JTextField input = new JTextField(LocalDateTime.now(ZoneId.of("Asia/Kolkata")).format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")),20);
        JComboBox<String> zone = new JComboBox<>(ZoneId.getAvailableZoneIds().stream().sorted().toArray(String[]::new)); zone.setSelectedItem("Europe/London"); JLabel result=new JLabel("Converted time appears here."); result.setFont(new Font("SansSerif",Font.BOLD,16));
        JLabel title=new JLabel("World Time Zone Converter");title.setFont(new Font("SansSerif",Font.BOLD,22)); JButton convert=new JButton("Convert from India Standard Time");styleButton(convert);
        c.gridx=0;c.gridy=0;c.gridwidth=2;panel.add(title,c);c.gridwidth=1;c.gridy=1;panel.add(new JLabel("Date and time (dd-MM-yyyy HH:mm:ss):"),c);c.gridx=1;panel.add(input,c);c.gridx=0;c.gridy=2;panel.add(new JLabel("Target time zone:"),c);c.gridx=1;panel.add(zone,c);c.gridx=0;c.gridy=3;c.gridwidth=2;panel.add(convert,c);c.gridy=4;panel.add(result,c);
        convert.addActionListener(e -> { try { LocalDateTime ldt=LocalDateTime.parse(input.getText().trim(),DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")); ZonedDateTime ist=ldt.atZone(ZoneId.of("Asia/Kolkata")); ZonedDateTime converted=ist.withZoneSameInstant(ZoneId.of((String)zone.getSelectedItem())); result.setText(converted.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss z  (XXX)"))); } catch(DateTimeException ex) { JOptionPane.showMessageDialog(panel,"Check the date/time format and selected time zone.","Invalid time",JOptionPane.WARNING_MESSAGE); } });
        return panel;
    }

    private JPanel translatorPanel() {
        JPanel panel=new JPanel(new BorderLayout(12,12));panel.setBorder(new EmptyBorder(18,18,18,18));panel.setBackground(PALE);
        JLabel info=new JLabel("Translation uses an online service in your browser; internet access is required.");
        JTextArea text=new JTextArea(8,40);text.setLineWrap(true);text.setWrapStyleWord(true);text.setText("Enter text to translate...");
        JComboBox<String> source=new JComboBox<>(new String[]{"Auto-detect","English","Tamil","Hindi","French","Spanish","German","Japanese","Chinese","Arabic"});
        JComboBox<String> target=new JComboBox<>(new String[]{"Tamil","English","Hindi","French","Spanish","German","Japanese","Chinese","Arabic"});
        JPanel controls=new JPanel(new FlowLayout(FlowLayout.LEFT));controls.setOpaque(false);controls.add(new JLabel("From:"));controls.add(source);controls.add(new JLabel("To:"));controls.add(target);JButton translate=new JButton("Open translation");styleButton(translate);controls.add(translate);
        translate.addActionListener(e->{String value=text.getText().trim();if(value.isEmpty()){JOptionPane.showMessageDialog(panel,"Enter some text first.");return;}String sl=langCode((String)source.getSelectedItem()),tl=langCode((String)target.getSelectedItem());String url="https://translate.google.com/?sl="+sl+"&tl="+tl+"&text="+encode(value)+"&op=translate";openBrowser(url,"Could not open the translation service in a browser.");});
        panel.add(info,BorderLayout.NORTH);panel.add(new JScrollPane(text),BorderLayout.CENTER);panel.add(controls,BorderLayout.SOUTH);return panel;
    }

    static double convertCurrency(double amount, double inrPerBaseUnit, double inrPerTargetUnit) {
        if (!Double.isFinite(amount) || amount < 0 || inrPerBaseUnit <= 0 || inrPerTargetUnit <= 0) throw new IllegalArgumentException("Invalid currency conversion input");
        return amount * inrPerBaseUnit / inrPerTargetUnit;
    }

    static ZonedDateTime convertFromIndia(LocalDateTime localTime, ZoneId targetZone) {
        return localTime.atZone(ZoneId.of("Asia/Kolkata")).withZoneSameInstant(targetZone);
    }

    private static String langCode(String language) {
        return switch(language) { case "Auto-detect" -> "auto"; case "English" -> "en"; case "Tamil" -> "ta"; case "Hindi" -> "hi"; case "French" -> "fr"; case "Spanish" -> "es"; case "German" -> "de"; case "Japanese" -> "ja"; case "Chinese" -> "zh-CN"; case "Arabic" -> "ar"; default -> "auto"; };
    }

    private static JPanel titled(String title, Component content) { JPanel p=new JPanel(new BorderLayout());p.setBorder(BorderFactory.createTitledBorder(title));p.add(content,BorderLayout.CENTER);return p; }
    private static void styleTable(JTable table) { table.setRowHeight(26);table.setFillsViewportHeight(true);table.setAutoCreateRowSorter(true);table.getTableHeader().setFont(new Font("SansSerif",Font.BOLD,13)); }
    private static void styleButton(AbstractButton b) {
        // Force consistent button colors across Windows, Linux, and macOS Look & Feels.
        // Some native Look & Feels ignore setBackground/setForeground unless the UI is overridden.
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        b.setBackground(new Color(26, 47, 67));       // dark navy
        b.setForeground(Color.WHITE);                 // high-contrast text
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setFocusPainted(false);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(33, 150, 145), 2),
                new EmptyBorder(7, 12, 7, 12)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
    private static void openBrowser(String url, String error) { try { if(!Desktop.isDesktopSupported()) throw new UnsupportedOperationException(); Desktop.getDesktop().browse(URI.create(url)); } catch(Exception ex){ JOptionPane.showMessageDialog(null,error+"\n"+ex.getMessage(),"Browser error",JOptionPane.ERROR_MESSAGE); } }
    private static String encode(String s) { return URLEncoder.encode(s,StandardCharsets.UTF_8); }

    private static Map<String,String> buildTableMap() {
        String[][] pairs = {
            {"Alaska","alaska"},{"Argentina","argentina"},{"Austria","austria"},{"Bahamas","bahamanas"},{"Bali","bali"},{"Belgium","belgium"},{"Boston","boston"},{"Brazil","brazil"},{"Brisbane","brisbane"},{"California","california"},{"Canada","canada"},{"Chicago","chicago"},{"Chile","chile"},{"China","china"},{"Colombia","colombia"},{"Costa Rica","costarica"},{"Croatia","croatia"},{"Cuba","cuba"},{"Washington DC","dc"},{"Denmark","denmark"},{"Dubai","dubai"},{"Ecuador","ecuador"},{"Egypt","egypt"},{"England","england"},{"Ethiopia","ethiopia"},{"Fiji","fiji"},{"France","france"},{"Germany","germany"},{"Gold Coast","goldcoast"},{"Greece","greece"},{"Hawaii","hawaii"},{"Hong Kong","hongkong"},{"India","india"},{"Indonesia","indonesia"},{"Iran","iran"},{"Israel","israel"},{"Italy","italy"},{"Japan","japan"},{"Kenya","kenya"},{"Kuwait","kuwait"},{"London","london"},{"Las Vegas","losvegas"},{"Madagascar","madagascar"},{"Malaysia","malaysia"},{"Maldives","maldives"},{"Mauritius","mauritius"},{"Melbourne","melbourne"},{"Mexico","mexico"},{"Miami","miami"},{"Morocco","moroco"},{"Nepal","nepal"},{"Netherlands","nether"},{"New York","newyork"},{"New Zealand","newzeland"},{"Oman","oman"},{"Peru","peru"},{"Portugal","portugal"},{"Qatar","qatar"},{"San Diego","sandiego"},{"Saudi Arabia","saudi"},{"Singapore","singapore"},{"South Korea","skorea"},{"Spain","spain"},{"Sweden","sweden"},{"Switzerland","switz"},{"Sydney","sydney"},{"Tanzania","tanzania"},{"Thailand","thailand"},{"Turkey","turkey"},{"Uganda","uganda"},{"Vietnam","vietnam"},{"Zambia","zambia"},{"Zimbabwe","zimbabwe"}
        };
        Map<String,String> map=new LinkedHashMap<>();for(String[] pair:pairs)map.put(pair[0],pair[1]);return Collections.unmodifiableMap(map);
    }

    private static final class DatabaseService {
        private final String host=System.getenv().getOrDefault("TOURISM_DB_HOST","localhost");
        private final String user=System.getenv().getOrDefault("TOURISM_DB_USER","root");
        private final String password=System.getenv().getOrDefault("TOURISM_DB_PASSWORD","root");
        List<String[]> readRows(String schema,String table,String col1,String col2) throws SQLException {
            if(!table.matches("[a-z]+") || !(schema.equals("places") || schema.equals("seasons"))) throw new SQLException("Invalid table/schema name");
            String sql="SELECT `"+col1+"`, `"+col2+"` FROM `"+table+"`";
            String url="jdbc:mysql://"+host+":3306/"+schema+"?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC";
            List<String[]> rows=new ArrayList<>();
            try(Connection connection=DriverManager.getConnection(url,user,password);Statement statement=connection.createStatement();ResultSet rs=statement.executeQuery(sql)) {
                while(rs.next()) rows.add(new String[]{Objects.toString(rs.getString(1),""),Objects.toString(rs.getString(2),"")});
            }
            return rows;
        }
        List<String[]> readTravelPackages() throws SQLException {
            String url = "jdbc:mysql://localhost:3306/tourism_packages"
                    + "?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC";

            String sql = """
                    SELECT package_id, package_name, duration_days,
                        duration_nights, destinations, min_price,
                        max_price, currency
                    FROM travel_packages
                    ORDER BY package_id
                    """;

            List<String[]> packages = new ArrayList<>();

            try (Connection connection =
                        DriverManager.getConnection(url, user, password);
                Statement statement = connection.createStatement();
                ResultSet rs = statement.executeQuery(sql)) {

                while (rs.next()) {
                    packages.add(new String[]{
                            rs.getString("package_id"),
                            rs.getString("package_name"),
                            rs.getString("duration_days"),
                            rs.getString("duration_nights"),
                            rs.getString("destinations"),
                            rs.getString("min_price"),
                            rs.getString("max_price"),
                            rs.getString("currency")
                    });
                }
            }

            return packages;
        }

        List<String[]> readPackageItinerary(int packageId) throws SQLException {
            String url = "jdbc:mysql://localhost:3306/tourism_packages"
                    + "?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC";
            String sql = """
                    SELECT day_number, day_title, activities
                    FROM package_itinerary
                    WHERE package_id = ?
                    ORDER BY day_number
                    """;
            List<String[]> itinerary = new ArrayList<>();
            try (Connection connection = DriverManager.getConnection(url, user, password);
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, packageId);
                try (ResultSet rs = statement.executeQuery()) {
                    while (rs.next()) {
                        itinerary.add(new String[]{rs.getString("day_number"),
                                rs.getString("day_title"), rs.getString("activities")});
                    }
                }
            }
            return itinerary;
        }
    }
}
