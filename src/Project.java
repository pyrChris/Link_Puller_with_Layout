import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.util.Scanner;

public class Project{
    private JFrame mainFrame;
    private JLabel inputLabel, filterLabel;
    private JPanel inputPanel, buttonPanel, controlPanel;
    private JScrollPane displayPanel;
    private JTextArea displayArea;
    private JTextField inputField, filterField;
    private JButton submitButton, resetButton, toggleButton;
    private int WIDTH=800;
    private int HEIGHT=700;

    private String inputContent;
    private String filterContent;
    private boolean filterToggle = true;

    public static void main(String[] args) {
        Project project = new Project();
    }

    public Project() {
        prepareGUI();
        showEventDemo();
    }

    private void prepareGUI() {
        mainFrame = new JFrame("PROJECT");
        mainFrame.setSize(WIDTH, HEIGHT);
        mainFrame.setLayout(new BorderLayout());

        mainFrame.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent windowEvent) {
                System.exit(0);
            }
        });

        controlPanel = new JPanel();
        controlPanel.setLayout(new GridLayout(2,1)); //set the layout of the panel

        inputPanel = new JPanel();
        inputPanel.setLayout(new FlowLayout());

        inputField = new JTextField(20);
        filterField = new JTextField(20);
        inputLabel = new JLabel("input");
        filterLabel = new JLabel("filter");
        inputPanel.add(inputLabel);
        inputPanel.add(inputField);
        inputPanel.add(filterLabel);
        inputPanel.add(filterField);

        buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout());

        controlPanel.add(inputPanel);
        controlPanel.add(buttonPanel);
        mainFrame.add(controlPanel,BorderLayout.NORTH);

        displayArea = new JTextArea();
        displayArea.setLineWrap(true);
        displayPanel = new JScrollPane(displayArea);
        mainFrame.add(displayPanel,BorderLayout.CENTER);

        mainFrame.setVisible(true);
    }

    void showEventDemo() {
        submitButton = new JButton("Submit");
        resetButton = new JButton("Reset");
        toggleButton = new JButton("Toggle Filter");

        submitButton.setActionCommand("Submit");
        resetButton.setActionCommand("Reset");
        toggleButton.setActionCommand("Toggle Filter");

        submitButton.addActionListener(new ButtonClickListener());
        resetButton.addActionListener(new ButtonClickListener());
        toggleButton.addActionListener(new ButtonClickListener());

        buttonPanel.add(submitButton);
        buttonPanel.add(resetButton);
        buttonPanel.add(toggleButton);

        mainFrame.setVisible(true);
    }

    private class ButtonClickListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            String command = e.getActionCommand();
            if (command.equals("Submit")) {
                inputContent = inputField.getText();
                filterContent = filterField.getText();
                if(filterToggle){
                    processLink(inputContent, filterContent);
                }
                else{
                    processLink(inputContent, "");
                }
            } else if (command.equals("Reset")) {
                inputField.setText("");
                filterField.setText("");
                displayArea.setText("");
            } else if (command.equals("Toggle Filter")) {
                filterToggle = !filterToggle;
                displayArea.setText("");
                if(filterToggle){
                    processLink(inputContent, filterContent);
                }
                else{
                    processLink(inputContent, "");
                }
            }
        }
    }

    public void processLink(String inputURL, String inputFilter){

        //definition of variables used
        String link = "";
        String filterString;
        int index;
        int trackerEnd;
        boolean specialStat = false;

        //new scanner object
        Scanner input = new Scanner(System.in);

        try {
            link = inputURL;
            filterString = inputFilter;
            //cast the link we entered to URL
            URL url = new URL(link);

            URLConnection urlc = url.openConnection();
            urlc.setRequestProperty("User-Agent", "Mozilla 5.0 (Windows; U; " + "Windows NT 5.1; en-US; rv:1.8.0.11) ");
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(urlc.getInputStream())
            );


            String line;
            //each loop in the following while loop is the reading of one line
            displayArea.setText("");
            while ( (line = reader.readLine()) != null ) {

                //detects if the line contains elements of a link, and looks for the link only if there is
                if(line.contains("href=\"") || line.contains("url=")) {

                    //initialize processedString
                    String processedString = line;

                    //the while loop runs only when the processedString still contains a link element, so that the program looks for the multiple links in one line
                    while(processedString.contains("href=")){

                        //set the index variable to the index of the first link element
                        index = processedString.indexOf("href=");
                        //create a substring from after the "href="
                        processedString = processedString.substring(index+6);
                        //the for loop looks for the symbol that marks the end of a link
                        for(int i=0;i<processedString.length();i++){

                            //if the program detects the ending mark, it executes the following
                            if(processedString.charAt(i) == '"' || processedString.charAt(i) == '\'' || processedString.charAt(i) == ' ' || processedString.charAt(i) == '}'){
                                trackerEnd = i;

                                //check if the link contains the filter, and output only if the filter is present
                                if(processedString.substring(0,trackerEnd).contains(filterString)){
                                    displayArea.append(processedString.substring(0, trackerEnd) + "\n");                                    }

                                //delete the processed part from processedString
                                processedString = processedString.substring(trackerEnd);
                                break;
                            }
                        }
                    }
                }
            }
            reader.close();
        }
        //exceptions
        catch(Exception ex) {
            //print out error
            String error = ex.toString();
            displayArea.setText("Error: "+ex);

            //if the link is invalid, suggest a correct link
            if(error.contains("MalformedURLException: no protocol")){
                displayArea.append("\n" + "do you mean: www." + link + ".com");
            }
        }
    }
}

