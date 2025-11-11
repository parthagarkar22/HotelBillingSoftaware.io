/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JInternalFrame.java to edit this template
 */
package hotelsoftware;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import javax.swing.JOptionPane;
import java.util.*;
import javax.swing.ComboBoxModel;
import javax.swing.DefaultComboBoxModel;
import javax.swing.table.*;
import javax.swing.event.*;

import java.io.*;
import com.itextpdf.text.Document;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Element;


public class BillingFrame extends javax.swing.JInternalFrame implements InternalFrameListener {

    /**
     * Creates new form BillingFrame
     */
    public BillingFrame() {
        super("BILLING SECTION", true, true, true, true);
        initComponents();
        
        /*
        String d = new java.util.Date().toString();
        
        String year = d.substring(24);
        String mon = d.substring(4, 7).toUpperCase();
        String date = d.substring(8, 10);
        
        String month = "";
        
        switch(mon)
        {
            case "JAN": month = "01"; break;
            case "FEB": month = "02"; break;
            case "MAR": month = "03"; break;
            case "APR": month = "04"; break;
            case "MAY": month = "05"; break;
            case "JUN": month = "06"; break;
            case "JUL": month = "07"; break;
            case "AUG": month = "08"; break;
            case "SEP": month = "09"; break;
            case "OCT": month = "10"; break;
            case "NOV": month = "11"; break;
            case "DEC": month = "12"; break;
        }
        
        String bill_date = year+"-"+month+"-"+date;
        txt_bill_date.setText(bill_date);
        */
        
        java.time.LocalDate current_date = java.time.LocalDate.now();
       // JOptionPane.showMessageDialog(this, current_date.toString());
        txt_bill_date.setText(current_date.toString());
         
        /*
        java.time.LocalTime current_time = java.time.LocalTime.now();     
        txt_bill_time.setText(current_time.toString());
        */
       // JOptionPane.showMessageDialog(this, current_time.toString());
       
       java.time.ZonedDateTime t = java.time.ZonedDateTime.now(java.time.ZoneId.of("Asia/Kolkata"));
       java.time.format.DateTimeFormatter  tf = java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss");
       String formatted_time = t.format(tf);
       txt_bill_time.setText(formatted_time);
        
        getDishes();        
        
        // Dynamically adding items in the JCombox for table-no
        String tn[] = {"SELECT TABLE", "TABLE-1", "TABLE-2", "TABLE-3"};
        Vector <String> table_names = new Vector <String>();
        for(String e : tn)
            table_names.add(e);
        
        DefaultComboBoxModel model1 = new DefaultComboBoxModel(table_names);
        jcbox_table_no.setModel(model1);
        
        // Dyanmically adding items in the JCombox for waiter-name
        
        String wnames[] = {"SELECT WAITER", "JACK", "JAMES", "WILLIAM"};
        Vector <String> waiter_names = new Vector <String>();
        for(String e : wnames)
            waiter_names.add(e);
        
        DefaultComboBoxModel model2 = new DefaultComboBoxModel(waiter_names);
        jcbox_waiter_name.setModel(model2);
        
        // setting JTable
        cols = new Vector <String>();
        String col_names[] = {"DISH NAME", "PRICE (RS.)", "QUANTITY", "TOTAL (RS.)"};
        for(String cn : col_names)
            cols.add(cn);
        
        rows = new Vector <Vector>();
        
        table_model = new DefaultTableModel(rows, cols);
        table_billing_items.setModel(table_model);
        
        
        // setting table-header
        JTableHeader th = table_billing_items.getTableHeader();
        th.setBackground(Color.PINK);
        th.setForeground(Color.BLUE);
        th.setFont(new Font("Calibri", Font.BOLD, 20));
        
        // setting bill_number
        getMaxBillNo();
        
        this.addInternalFrameListener(this);
        this.setSize(1100, 670);
        this.setVisible(true);
    }
    
    @Override
    public void internalFrameOpened(InternalFrameEvent e){}
    
    @Override
    public void internalFrameActivated(InternalFrameEvent e){}
    
    @Override
    public void internalFrameDeactivated(InternalFrameEvent e){}
    
    @Override
    public void internalFrameIconified(InternalFrameEvent e){}
    
    @Override
    public void internalFrameDeiconified(InternalFrameEvent e){}
    
    @Override
    public void internalFrameClosed(InternalFrameEvent e){}
    
    @Override
    public void internalFrameClosing(InternalFrameEvent e)
    {
        MyFrame.f2 = null;
    }
    
    public void getMaxBillNo()
    {
        try
        {
            max_bill_no = 0;
            String sql = "select max(bill_no) from bills";
            connect();
            ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            if(rs.next())
            {
                max_bill_no = rs.getInt(1) + 1;
            }
            else
                max_bill_no = 1;
            
            rs.close();
            ps.close();
            disconnect();
            txt_bill_no.setText(max_bill_no+"");
        }
        catch(Exception ex)
        {
            JOptionPane.showMessageDialog(this, ex);
        }
    }
    
    public static void connect() throws ClassNotFoundException, SQLException
    {
        Class.forName("com.mysql.cj.jdbc.Driver");
        con = DriverManager.getConnection("jdbc:mysql://localhost:3306/myhoteldb", "root", "super");
    }
    
    public static void disconnect() throws SQLException
    {
        if(con.isClosed() == false)
            con.close();
    }
    
    public void getDishes()
    {
        try
        {
            String sql = "select dish_name from dishes order by dish_name asc";
            connect();
            ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            dishes_list = new java.util.Vector <String>();
            
            while(rs.next())
            dishes_list.add(rs.getString("dish_name"));
            
            rs.close();
            ps.close();
            disconnect();

            list_dishes.setListData(dishes_list);
        }
        catch(Exception ex)
        {
            JOptionPane.showMessageDialog(this, ex);
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        txt_search = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txt_bill_no = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txt_bill_date = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        txt_cust_name = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        txt_cust_mob_no = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        jcbox_table_no = new javax.swing.JComboBox<>();
        jLabel8 = new javax.swing.JLabel();
        jcbox_waiter_name = new javax.swing.JComboBox<>();
        jPanel1 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        txt_dish_name = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        txt_dish_price = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        txt_quantity = new javax.swing.JTextField();
        jLabel17 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        table_billing_items = new javax.swing.JTable();
        jScrollPane3 = new javax.swing.JScrollPane();
        list_dishes = new javax.swing.JList<>();
        BtnDelete = new javax.swing.JButton();
        jLabel13 = new javax.swing.JLabel();
        txt_state_gst = new javax.swing.JTextField();
        jLabel14 = new javax.swing.JLabel();
        txt_central_gst = new javax.swing.JTextField();
        jLabel15 = new javax.swing.JLabel();
        txt_bill_without_gst = new javax.swing.JTextField();
        jLabel16 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        txt_bill_with_gst = new javax.swing.JTextField();
        jLabel18 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        btn_save_and_print = new javax.swing.JButton();
        jLabel21 = new javax.swing.JLabel();
        txt_bill_time = new javax.swing.JTextField();

        setPreferredSize(new java.awt.Dimension(750, 600));

        jLabel1.setFont(new java.awt.Font("Georgia", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(204, 0, 102));
        jLabel1.setText("*** Billing Section ***");

        jLabel2.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N
        jLabel2.setText("Search");

        txt_search.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N
        txt_search.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txt_searchActionPerformed(evt);
            }
        });

        jLabel3.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N
        jLabel3.setText("Bill No.");

        txt_bill_no.setEditable(false);
        txt_bill_no.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N

        jLabel4.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N
        jLabel4.setText("Bill Date");

        txt_bill_date.setEditable(false);
        txt_bill_date.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N

        jLabel5.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N
        jLabel5.setText("Customer Name");

        txt_cust_name.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N

        jLabel6.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N
        jLabel6.setText("Mobile  No.");

        txt_cust_mob_no.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N

        jLabel7.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N
        jLabel7.setText("Table No");

        jcbox_table_no.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N

        jLabel8.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N
        jLabel8.setText("Waiter Name");

        jcbox_waiter_name.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N

        jPanel1.setBackground(new java.awt.Color(255, 204, 204));

        jLabel9.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N
        jLabel9.setText("Dish Name");

        txt_dish_name.setEditable(false);
        txt_dish_name.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N

        jLabel10.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N
        jLabel10.setText("Dish Price");

        txt_dish_price.setEditable(false);
        txt_dish_price.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N

        jLabel11.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N
        jLabel11.setText("Quantity");

        txt_quantity.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N
        txt_quantity.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txt_quantityActionPerformed(evt);
            }
        });

        jLabel17.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N
        jLabel17.setText("Rs.");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(55, 55, 55)
                        .addComponent(jLabel9)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 208, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(14, 14, 14)
                        .addComponent(txt_dish_name)))
                .addGap(49, 49, 49)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel10)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(txt_dish_price, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel17)))
                .addGap(30, 30, 30)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel11)
                    .addComponent(txt_quantity, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(86, 86, 86))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(jLabel10)
                    .addComponent(jLabel11))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txt_dish_name, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txt_dish_price, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txt_quantity, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel17))
                .addContainerGap(21, Short.MAX_VALUE))
        );

        table_billing_items.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N
        table_billing_items.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        table_billing_items.setRowHeight(30);
        table_billing_items.setRowMargin(1);
        table_billing_items.setShowGrid(false);
        table_billing_items.setShowHorizontalLines(true);
        jScrollPane2.setViewportView(table_billing_items);

        list_dishes.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N
        list_dishes.addListSelectionListener(new javax.swing.event.ListSelectionListener() {
            public void valueChanged(javax.swing.event.ListSelectionEvent evt) {
                list_dishesValueChanged(evt);
            }
        });
        jScrollPane3.setViewportView(list_dishes);

        BtnDelete.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N
        BtnDelete.setText("Delete Selected Item");
        BtnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnDeleteActionPerformed(evt);
            }
        });

        jLabel13.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N
        jLabel13.setText("State G.S.T.");

        txt_state_gst.setEditable(false);
        txt_state_gst.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N
        txt_state_gst.setText("5");

        jLabel14.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N
        jLabel14.setText("Central G.S.T.");

        txt_central_gst.setEditable(false);
        txt_central_gst.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N
        txt_central_gst.setText("5");

        jLabel15.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N
        jLabel15.setText("Bill without G.S.T.");

        txt_bill_without_gst.setEditable(false);
        txt_bill_without_gst.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N
        txt_bill_without_gst.setText("0.0");

        jLabel16.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N
        jLabel16.setText("Rs.");

        jLabel12.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N
        jLabel12.setText("Bill with G.S.T.");

        txt_bill_with_gst.setEditable(false);
        txt_bill_with_gst.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N
        txt_bill_with_gst.setText("0.0");

        jLabel18.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N
        jLabel18.setText("Rs.");

        jLabel19.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N
        jLabel19.setText("%");

        jLabel20.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N
        jLabel20.setText("%");

        btn_save_and_print.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N
        btn_save_and_print.setText("SAVE AND PRINT");
        btn_save_and_print.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_save_and_printActionPerformed(evt);
            }
        });

        jLabel21.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N
        jLabel21.setText("Time");

        txt_bill_time.setEditable(false);
        txt_bill_time.setFont(new java.awt.Font("Calibri", 1, 18)); // NOI18N

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 250, Short.MAX_VALUE)
                            .addComponent(txt_search))
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                .addGap(36, 36, 36)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(jLabel3)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(txt_bill_no, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(jLabel4)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(txt_bill_date, javax.swing.GroupLayout.PREFERRED_SIZE, 127, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(jLabel21)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(txt_bill_time))
                                    .addGroup(layout.createSequentialGroup()
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jLabel5)
                                            .addComponent(jLabel6)
                                            .addComponent(jLabel7)
                                            .addComponent(jLabel8))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(txt_cust_name, javax.swing.GroupLayout.PREFERRED_SIZE, 415, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                                .addComponent(jcbox_waiter_name, javax.swing.GroupLayout.Alignment.LEADING, 0, 164, Short.MAX_VALUE)
                                                .addComponent(jcbox_table_no, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                .addComponent(txt_cust_mob_no, javax.swing.GroupLayout.Alignment.LEADING))))))
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jScrollPane2)
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                        .addComponent(BtnDelete)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 129, Short.MAX_VALUE)
                                        .addComponent(jLabel13)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txt_state_gst, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jLabel19)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(jLabel14)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txt_central_gst, javax.swing.GroupLayout.PREFERRED_SIZE, 77, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel20))
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                .addGap(333, 333, 333)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel15)
                                    .addComponent(jLabel12))
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(txt_bill_with_gst, javax.swing.GroupLayout.DEFAULT_SIZE, 86, Short.MAX_VALUE)
                                    .addComponent(txt_bill_without_gst))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel16)
                                    .addComponent(jLabel18, javax.swing.GroupLayout.Alignment.TRAILING))
                                .addGap(18, 18, 18)
                                .addComponent(btn_save_and_print))))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(330, 330, 330)
                        .addComponent(jLabel1))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel2)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txt_search, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(txt_bill_no, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4)
                    .addComponent(txt_bill_date, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel21)
                    .addComponent(txt_bill_time, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel5)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel6)
                                    .addComponent(txt_cust_mob_no, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addComponent(txt_cust_name, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel7)
                            .addComponent(jcbox_table_no, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel8)
                            .addComponent(jcbox_waiter_name, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(BtnDelete)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jLabel13)
                                .addComponent(txt_state_gst, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel14)
                                .addComponent(txt_central_gst, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel19)
                                .addComponent(jLabel20))))
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 400, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txt_bill_without_gst, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel16)
                            .addComponent(jLabel15))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel12)
                            .addComponent(txt_bill_with_gst, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel18)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addComponent(btn_save_and_print, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txt_searchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_searchActionPerformed
        // TODO add your handling code here:
        try
        {
            String search_text = txt_search.getText().trim().toUpperCase();
            String sql = "select dish_name from dishes where dish_name like '"+search_text+"%'";                                                
            connect();
            ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            
            dishes_list = new java.util.Vector <String>();
            
            while(rs.next())
                dishes_list.add(rs.getString("dish_name"));
            
            rs.close();
            ps.close();
            disconnect();
            
            list_dishes.setListData(dishes_list);                  
        }
        catch(Exception ex)
        {
            JOptionPane.showMessageDialog(this, ex);
        }
    }//GEN-LAST:event_txt_searchActionPerformed

    private void list_dishesValueChanged(javax.swing.event.ListSelectionEvent evt) {//GEN-FIRST:event_list_dishesValueChanged
        // TODO add your handling code here:
        try
        {
            if(list_dishes.getSelectedIndex() >= 0)
            {
                String dn = list_dishes.getSelectedValue();
                String sql = "select dish_price from dishes where dish_name = ?";
                connect();
                ps = con.prepareStatement(sql);
                ps.setString(1, dn);
                
                ResultSet rs = ps.executeQuery();
                double dp = 0;
                
                if(rs.next())
                {
                    dp =rs.getDouble("dish_price");
                }
                
                rs.close();
                ps.close();
                disconnect();
                
                txt_dish_name.setText(dn);
                txt_dish_price.setText(dp+"");
            }
        }
        catch(Exception ex)
        {
            JOptionPane.showMessageDialog(this, ex);
        }
    }//GEN-LAST:event_list_dishesValueChanged

    private void txt_quantityActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_quantityActionPerformed
        // TODO add your handling code here:
        try
        {
            String dname = txt_dish_name.getText().trim().toUpperCase();
            String dprice = txt_dish_price.getText().trim();
            String dqty  = txt_quantity.getText().trim();
            int quantity = 0;
            double dish_price = 0, amount = 0;
            
            String state_gst = txt_state_gst.getText().trim();
            String central_gst = txt_central_gst.getText().trim();
            String err_msg = "";
            double s_gst = 0, c_gst = 0;
            
            if(state_gst.length() == 0)
                err_msg = err_msg  + "State G.S.T. is required\n";
            else
                s_gst = Double.parseDouble(state_gst);
            
            if(central_gst.length() == 0)
                err_msg = err_msg + "Central G.S.T. is required\n";
            else
                c_gst = Double.parseDouble(central_gst);
            if(err_msg.length() == 0)
            {
                if(dname.length() != 0 && dprice.length() != 0 && dqty.length() != 0)
                {
                    quantity = quantity + Integer.parseInt(dqty);
                
                    if(quantity > 0)
                    {
                        dish_price = Double.parseDouble(dprice);
                        
                    
                        for(Vector <String> row : rows)
                        {
                            if(row.contains(dname))
                            {
                                quantity = quantity + Integer.parseInt(row.get(2).toString());
                                rows.remove(row);
                                break;
                            }
                        }
                        
                        amount = dish_price * quantity;
                        Vector <String> single_row = new Vector <String>();
                    
                        single_row.add(dname);
                        single_row.add(dish_price+"");
                        single_row.add(quantity+"");
                        single_row.add(amount+"");
                    
                        rows.add(single_row);
                        table_model.setDataVector(rows, cols);
                    
                        int total_rows = table_billing_items.getRowCount();
                        double bill_without_GST = 0, bill_with_GST = 0;
                        for(int i = 0; i < total_rows; i++)
                        bill_without_GST = bill_without_GST + Double.parseDouble(table_billing_items.getValueAt(i, 3).toString());
                    
                        txt_bill_without_gst.setText(bill_without_GST+"");
                    
                        double sg = (bill_without_GST / 100) * s_gst;
                        double cg = (bill_without_GST / 100) * c_gst;
                    
                         bill_with_GST = bill_without_GST + sg + cg;
                        txt_bill_with_gst.setText(bill_with_GST+"");
                        
                        txt_dish_name.setText("");
                        txt_dish_price.setText("");
                        txt_quantity.setText("");
                    }
                    else
                        JOptionPane.showMessageDialog(this, "Invalid quantity");
                }    
            }
            else
                JOptionPane.showMessageDialog(this, err_msg);
        }
        catch(Exception ex)
        {
            JOptionPane.showMessageDialog(this, ex);
        }
    }//GEN-LAST:event_txt_quantityActionPerformed

    private void BtnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnDeleteActionPerformed
        // TODO add your handling code here:
        try
        {
            if(table_billing_items.getRowCount() > 0)
            {
                int selected_row_index = table_billing_items.getSelectedRow();
                if(selected_row_index >= 0)
                {
                    // JOptionPane.showMessageDialog(this, "Selected row index = "+selected_row_index);
                    String dish_name = table_billing_items.getValueAt(selected_row_index, 0).toString();
                    
                    for(Vector <String> row : rows)
                    {
                        if(row.contains(dish_name))
                        {
                            rows.remove(row);
                            
                            String state_gst = txt_state_gst.getText().trim();
                            String central_gst = txt_central_gst.getText().trim();
                            String err_msg = "";
                            double s_gst = 0, c_gst = 0;
            
                            if(state_gst.length() == 0)
                            err_msg = err_msg  + "State G.S.T. is required\n";
                            else
                            s_gst = Double.parseDouble(state_gst);
            
                            if(central_gst.length() == 0)
                            err_msg = err_msg + "Central G.S.T. is required\n";
                            else
                            c_gst = Double.parseDouble(central_gst);
                            
                            if(err_msg.length() == 0)
                            {
                                int total_rows = table_billing_items.getRowCount();
                                double bill_without_GST = 0, bill_with_GST = 0;
                                for(int i = 0; i < total_rows; i++)
                                bill_without_GST = bill_without_GST + Double.parseDouble(table_billing_items.getValueAt(i, 3).toString());
                    
                                txt_bill_without_gst.setText(bill_without_GST+"");
                    
                                double sg = (bill_without_GST / 100) * s_gst;
                                double cg = (bill_without_GST / 100) * c_gst;
                    
                                bill_with_GST = bill_without_GST + sg + cg;
                                txt_bill_with_gst.setText(bill_with_GST+"");
                                
                                txt_dish_name.setText("");
                                txt_dish_price.setText("");
                                txt_quantity.setText("");
                            }
                            else
                                JOptionPane.showMessageDialog(this, err_msg);
                            
                            break;
                        }
                    }                    
                    
                    table_model.setDataVector(rows, cols);
                }
                else
                    JOptionPane.showMessageDialog(this, "No row selected ");
            }
        }
        catch(Exception ex)
        {
            JOptionPane.showMessageDialog(this, ex);
        }
    }//GEN-LAST:event_BtnDeleteActionPerformed

    private void btn_save_and_printActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_save_and_printActionPerformed
        // TODO add your handling code here:
        
        try
        {
            String err_msg = "";
            
            if(table_billing_items.getRowCount() > 0)
            {
                String cust_name = "", cust_mob_no ="", table_no = "", waiter_name = "";
                String bill_date = "", bill_time = "";
                double bill_without_gst = 0, bill_with_gst = 0;
                
                bill_date = txt_bill_date.getText().trim().toUpperCase();          
                bill_time = txt_bill_time.getText().trim();
                cust_name = txt_cust_name.getText().trim().toUpperCase();
                cust_mob_no = txt_cust_mob_no.getText().trim();
                
                if(cust_name.length() == 0)
                    err_msg = err_msg + "Customer name is required\n";
                
                if(cust_mob_no.length() == 0)
                    err_msg = err_msg + "Customer mobile no. is required\n";
                
                if(jcbox_table_no.getSelectedIndex() == 0)
                    err_msg = err_msg + "Table No. is required\n";
                else
                    table_no = jcbox_table_no.getSelectedItem().toString();
                
                if(jcbox_waiter_name.getSelectedIndex() == 0)
                    err_msg = err_msg + "Waiter name is required\n";
                else
                    waiter_name = jcbox_waiter_name.getSelectedItem().toString();
                
                bill_without_gst = Double.parseDouble(txt_bill_without_gst.getText().trim());
                bill_with_gst = Double.parseDouble(txt_bill_with_gst.getText().trim());                
                
                if(err_msg.length() == 0)
                {
                    // inserting in the bills table
                    String sql = "insert into bills (bill_date, bill_time, cust_name, mobile_no, table_no, waiter_name, bill_without_gst, bill_with_gst) values (?, ?, ?, ?, ?, ?, ?, ?)";
                    
                    connect();
                    ps = con.prepareStatement(sql);
                    ps.setDate(1, java.sql.Date.valueOf(bill_date));
                    ps.setString(2, bill_time);
                    ps.setString(3, cust_name);
                    ps.setString(4, cust_mob_no);
                    ps.setString(5, table_no);
                    ps.setString(6, waiter_name);
                    ps.setDouble(7, bill_without_gst);
                    ps.setDouble(8, bill_with_gst);
                    
                    int n = ps.executeUpdate();
                    ps.close();
                    disconnect();
                    int x = 0;
                    
                    if(n == 1)
                    {
                        // inserting into bill_details table
                        sql = "insert into bill_details values (?,  ?, ?, ?, ?)";
                        connect();
                        ps = con.prepareStatement(sql);
                        int bill_no = 0;                    
                        for(Vector <String> single_row : rows)
                        {                                                       
                            bill_no = Integer.parseInt(txt_bill_no.getText().trim());
                            String dish_name = single_row.get(0);
                            double dish_price = Double.parseDouble(single_row.get(1).toString());
                            int quantity = Integer.parseInt(single_row.get(2).toString());
                            double total = Double.parseDouble(single_row.get(3).toString());
                                                                                    
                            ps.setInt(1, bill_no);
                            ps.setString(2, dish_name);
                            ps.setDouble(3, dish_price);
                            ps.setInt(4, quantity);
                            ps.setDouble(5, total);
                            
                            x = ps.executeUpdate();
                            ps.clearParameters();
                        }
                        ps.close();
                        disconnect();
                        
                        if(n > 0 && x > 0)
                        {
                            // creating pdf

                            Document doc = new Document();
                            PdfWriter w = PdfWriter.getInstance(doc, new FileOutputStream("C:/bills_pdf/"+bill_no+".pdf"));
                            doc.open();
                            
                            // Title
                            com.itextpdf.text.Font f = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 18, com.itextpdf.text.Font.BOLD, BaseColor.RED);
                            Paragraph p = new Paragraph("*** BILL ***", f);
                            p.setAlignment(1);
                            doc.add(p);
                            
                            doc.add(new Paragraph("Bill Number: "+bill_no));
                            doc.add(new Paragraph("Bill Date: "+bill_date));
                            doc.add(new Paragraph("Bill Time: "+bill_time));
                            doc.add(new Paragraph("Customer Name: "+cust_name));
                            doc.add(new Paragraph("Mobile No.: "+cust_mob_no));
                            doc.add(new Paragraph("Table No.: "+table_no));
                            doc.add(new Paragraph("Waiter Name: "+waiter_name));
                            doc.add(new Paragraph("\n\n"));
                            doc.add(new Paragraph("Bill Details:"));

                            PdfPTable bill_table = new PdfPTable(4);
                            bill_table.setWidthPercentage(100);
                            bill_table.setSpacingBefore(11f);
                            bill_table.setSpacingAfter(11f);

                            float col_width[] = {3f, 2f, 2f, 2f};
                            bill_table.setWidths(col_width);

                            String cols[] = {"Dish Name", "Dish Rate", "Quantity", "Amount"};

                            for(int i = 0; i < cols.length; i++)
                            {
                                PdfPCell c = new PdfPCell(new Paragraph(cols[i], new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.TIMES_ROMAN, 11, com.itextpdf.text.Font.BOLD, BaseColor.BLACK)));
                                c.setHorizontalAlignment(Element.ALIGN_CENTER);       
                                bill_table.addCell(c);
                            }

                            for(Vector <String> single_row : rows)
                            {
                                for(Object item : single_row)
                                {
                                    PdfPCell c = new PdfPCell(new Paragraph((String)item));
                                    c.setHorizontalAlignment(Element.ALIGN_CENTER);       
                                    bill_table.addCell(c);
                                }
                            }

                            doc.add(bill_table);

                            p = new Paragraph("State G.S.T.: 5%");
                            p.setAlignment(2);
                            doc.add(p);
                            
                            p = new Paragraph("Central G.S.T.: 5%");
                            p.setAlignment(2);
                            doc.add(p);                            
                            
                            p = new Paragraph("Bill without G.S.T.: "+bill_without_gst+" Rs.");
                            p.setAlignment(2);
                            doc.add(p);
                            
                            p = new Paragraph("Bill with G.S.T.: "+bill_with_gst+" Rs.");
                            p.setAlignment(2);
                            doc.add(p);

                            p = new Paragraph("*** Thank You!!! ***");
                            p.setAlignment(1);
                            doc.add(p);

                            p = new Paragraph("*** Visit Again!!!***");
                            p.setAlignment(1);
                            doc.add(p);
                            
                            doc.close();
                            w.close();	

                            JOptionPane.showMessageDialog(this, "Bill Saved..");
                        }
                        else
                            JOptionPane.showMessageDialog(this, "Bill Not Saved..");
                    }
                    else
                        JOptionPane.showMessageDialog(this, "Bill not saved..");
                }
                else
                    JOptionPane.showMessageDialog(this, err_msg);
            }
            else
                JOptionPane.showMessageDialog(this, "No item/dish added in the bill");
        }
        catch(Exception ex)
        {
            JOptionPane.showMessageDialog(this, ex);
        }
    }//GEN-LAST:event_btn_save_and_printActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BtnDelete;
    private javax.swing.JButton btn_save_and_print;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JComboBox<String> jcbox_table_no;
    private javax.swing.JComboBox<String> jcbox_waiter_name;
    private javax.swing.JList<String> list_dishes;
    private javax.swing.JTable table_billing_items;
    private javax.swing.JTextField txt_bill_date;
    private javax.swing.JTextField txt_bill_no;
    private javax.swing.JTextField txt_bill_time;
    private javax.swing.JTextField txt_bill_with_gst;
    private javax.swing.JTextField txt_bill_without_gst;
    private javax.swing.JTextField txt_central_gst;
    private javax.swing.JTextField txt_cust_mob_no;
    private javax.swing.JTextField txt_cust_name;
    private javax.swing.JTextField txt_dish_name;
    private javax.swing.JTextField txt_dish_price;
    private javax.swing.JTextField txt_quantity;
    private javax.swing.JTextField txt_search;
    private javax.swing.JTextField txt_state_gst;
    // End of variables declaration//GEN-END:variables
    private static  java.sql.Connection con;
    private static java.sql.PreparedStatement ps;
    public Vector <String> dishes_list;
    private Vector <String> cols;
    private Vector <Vector> rows;
    private DefaultTableModel table_model;
    private int max_bill_no;
}
