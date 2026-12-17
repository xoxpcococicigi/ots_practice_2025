import org.neo4j.dbms.api.DatabaseManagementServiceBuilder;
import org.neo4j.graphdb.Transaction;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Path;
import java.util.*;
import javax.swing.*;
import javax.imageio.ImageIO;

// Java 21, Neo4j 2025.10.1. Arguments: database home, lab number (3 or 4), optional --gui
public class LabView {
 static boolean gui;
 static void save(String file,JComponent p,int h)throws Exception{
  p.setSize(1120,h); p.doLayout();
  var im=new BufferedImage(2240,h*2,BufferedImage.TYPE_INT_RGB);
  var g=im.createGraphics();g.scale(2,2);
  g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
  p.printAll(g);g.dispose();ImageIO.write(im,"png",new File(file+".png"));
  if(gui) SwingUtilities.invokeLater(()->{
   var f=new JFrame(file);p.setPreferredSize(p.getSize());f.add(new JScrollPane(p));
   f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);f.setSize(1150,720);f.setVisible(true);
  });
 }
 static void table(Transaction tx,String file,String query,int... widths)throws Exception{
  var r=tx.execute(query);var cols=r.columns();var data=new ArrayList<Object[]>();
  while(r.hasNext()){var row=r.next();data.add(cols.stream().map(row::get).toArray());}
  var t=new JTable(data.toArray(Object[][]::new),cols.toArray());
  t.setRowHeight(42);t.setFont(new Font("Arial",0,21));t.setGridColor(new Color(0xcfdde6));
  t.setEnabled(false);t.setForeground(new Color(0x163247));
  var head=t.getTableHeader();head.setFont(new Font("Arial",1,21));
  head.setBackground(new Color(0xd9edf3));head.setPreferredSize(new Dimension(1120,48));
  for(int i=0;i<widths.length;i++)t.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
  var p=new JPanel(new BorderLayout());p.add(head,"North");p.add(t,"Center");
  int h=42*data.size();t.setSize(1120,h);t.doLayout();save(file,p,h+48);
 }
 static void graph(Transaction tx)throws Exception{
  var r=tx.execute("MATCH (s:Step)-[:MATERIALIZES_IN]->(a:Action)-[:TRIGGERS]->(e:Event) RETURN s.name AS step,a.name AS act,e.name AS event ORDER BY id(a)");
  var rows=new ArrayList<Map<String,Object>>();while(r.hasNext())rows.add(r.next());
  save("graph4",new JPanel(){
   void box(Graphics g,int x,int y,String text,int color){
    g.setColor(new Color(color));g.fillRoundRect(x,y,312,44,16,16);
    g.setColor(new Color(0x102e43));g.drawString(text,x+156-g.getFontMetrics().stringWidth(text)/2,y+29);
   }
   void arrow(Graphics g,int x,int y,int end){
    g.setColor(new Color(0x47738a));g.drawLine(x,y,x+72,end);
    g.fillPolygon(new int[]{x+72,x+62,x+62},new int[]{end,end-5,end+5},3);
   }
   public void paintComponent(Graphics g){
    g.setColor(Color.WHITE);g.fillRect(0,0,getWidth(),getHeight());
    g.setColor(new Color(0x19394e));g.setFont(new Font("Arial",1,21));
    g.drawString("Step",140,26);g.drawString("Action",530,26);g.drawString("Event",915,26);
    g.setFont(new Font("Arial",0,16));g.drawString("MATERIALIZES_IN",282,53);g.drawString("TRIGGERS",711,53);
    g.setFont(new Font("Arial",0,21));
    for(int j=0;j<rows.size();j++){
     var row=rows.get(j);int y=68+60*j;int first=j,last=j;
     while(first>0 && rows.get(first-1).get("step").equals(row.get("step")))first--;
     while(last+1<rows.size() && rows.get(last+1).get("step").equals(row.get("step")))last++;
     int sy=68+30*(first+last);
     if(first==j)box(g,20,sy,row.get("step").toString(),0xdce9fe);
     arrow(g,332,sy+22,y+22);box(g,404,y,row.get("act").toString(),0xd5f2ea);
     arrow(g,716,y+22,y+22);box(g,788,y,row.get("event").toString(),0xffe6bf);
    }
   }
  },70+60*rows.size());
 }
 public static void main(String[] args)throws Exception{
  gui=args.length>2 && args[2].equals("--gui");
  var svc=new DatabaseManagementServiceBuilder(Path.of(args[0])).build();
  try(var tx=svc.database("neo4j").beginTx()){
   if(args[1].equals("3")){
    table(tx,"tracks","MATCH (t:Track)-[:HAS_ARTIST]->(a:Artist) RETURN t.title AS Track,a.name AS Artist,t.duration AS Seconds,t:LongTrack AS LongTrack ORDER BY Seconds DESC",420,260,220,220);
    table(tx,"albums","MATCH (a:Artist)-[:IS_AUTHOR_OF]->(b:Album) RETURN a.name AS Artist,b.title AS Album,b.year AS Year ORDER BY Year",360,540,220);
   }else{
    graph(tx);
    table(tx,"events","MATCH (a:Action)-[:INVOLVES_INTERACTION_WITH]->(i:Interface),(a)-[:TRIGGERS]->(e:Event) RETURN i.codename AS Interface,a.type AS Type,e.name AS Event ORDER BY id(a)",415,180,525);
   }
  }finally{svc.shutdown();}
 }
}
