import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.util.Scanner;
import java.util.concurrent.Flow;


public class Project{
    private JFrame mainFrame;
    private JLabel inputLabel, filterLabel, statusLabel;
    private JPanel inputPanel, buttonPanel, controlPanel;
    private JTextArea ta; //typing area
    private JTextField inputField, filterField;
    private JButton submitButton, resetButton, toggleButton;
    private int WIDTH=800;
    private int HEIGHT=700;

    public static void main(String[] args) {
        Project project = new Project();
    }

    public Project() {
        prepareGUI();
        showEventDemo();
        //a while loop is used so that the program keeps processing links until the user stops the program
        while(true){

        }
    }

    private void prepareGUI() {
        mainFrame = new JFrame("Java SWING Examples");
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

        ta = new JTextArea();
        ta.setBounds(50, 5, WIDTH-100, HEIGHT-50);
        mainFrame.add(ta,BorderLayout.SOUTH);//add typing area
        mainFrame.setVisible(true);
    }

    void showEventDemo() {
        submitButton = new JButton("Submit");
        resetButton = new JButton("Reset");
        toggleButton = new JButton("Toggle Filter");

        submitButton.setActionCommand("Submit");
        resetButton.setActionCommand("Reset");
        toggleButton.setActionCommand("Toggle Filter");

//        okButton.addActionListener(new ButtonClickListener());
//        submitButton.addActionListener(new ButtonClickListener());
//        cancelButton.addActionListener(new ButtonClickListener());

        buttonPanel.add(submitButton);
        buttonPanel.add(resetButton);
        buttonPanel.add(toggleButton);

        mainFrame.setVisible(true);
    }

    public void processLink(){

        //definition of variables used
        String link = "";
        String filterString;
        int index;
        int trackerEnd;
        boolean specialStat = false;

        //new scanner object
        Scanner input = new Scanner(System.in);

        try {
            //prompting the initial user input
            System.out.print("Enter the link: ");
            link = input.nextLine();

            //special cases of user input
            //for each special input, output the corresponding link and indicate the link is special
            switch(link){
                case "Happy Thanks Giving":
                    System.out.println("try this: https://en.wikipedia.org/wiki/Thanksgiving");
                    specialStat = true;
                    break;
                case "Merry Christmas":
                    System.out.println("try this: https://en.wikipedia.org/wiki/Christmas");
                    specialStat = true;
                    break;
                case "Happy New Year":
                    System.out.println("try this: https://en.wikipedia.org/wiki/New_Year");
                    specialStat = true;
                    break;
            }

            //if the link is special, the program ends, else the program runs the rest
            if(!specialStat){
                //cast the link we entered to URL
                URL url = new URL(link);

                //prompting the user to enter the filter
                System.out.print("Enter the filter name: ");
                filterString = input.nextLine();

                URLConnection urlc = url.openConnection();
                urlc.setRequestProperty("User-Agent", "Mozilla 5.0 (Windows; U; " + "Windows NT 5.1; en-US; rv:1.8.0.11) ");
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(urlc.getInputStream())
                );


                String line;
                //each loop in the following while loop is the reading of one line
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
                                        System.out.println(processedString.substring(0,trackerEnd));
                                    }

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
        }
        //exceptions
        catch(Exception ex) {
            //print out error
            System.out.println("Error: "+ex);
            String error = ex.toString();

            //if the link is invalid, suggest a correct link
            if(error.contains("MalformedURLException: no protocol")){
                System.out.println("do you mean: www." + link + ".com");
            }
        }
    }
}

//todo: make Jbuttons public; make buttons: submit, reset, toggle filter
