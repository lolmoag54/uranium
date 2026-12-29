// Essai du calcul de circuit, sans le jeu : javac UraniumCircuit.java CircuitTest.java puis java CircuitTest
import net.mcreator.uranium.UraniumCircuit; import net.mcreator.uranium.UraniumCircuit.*;
public class CircuitTest {
  static void show(String n, UraniumCircuit c){ double got=0; StringBuilder s=new StringBuilder(); for(Load d:c.loads){got+=d.got; s.append(String.format(" [%.1fV %.0f/%.0fW %s]",c.volts[d.node],d.got,d.want,d.state));} double src=0; StringBuilder q=new StringBuilder(); for(Source z:c.sources){src+=z.watts;q.append(String.format(" %.0f/%.0f%s",z.watts,z.max,z.tripped?"!":""));}
    System.out.printf("%s : ref %.0f part %.3f perte %.0f bilan %.2f%% sources%s charges%s%n",n,c.reference,c.share,c.lost,src==0?0:100*(src-got-c.lost)/src,q,s.length()>400?s.substring(0,200)+"...":s); }
  static UraniumCircuit line(int n,double r,double max,double want){ var c=new UraniumCircuit(n); for(int i=0;i<n-1;i++)c.lines.add(new Line(i,i+1,r)); c.sources.add(new Source(0,120,max)); c.loads.add(new Load(n-1,90,132,want)); return c; }
  public static void main(String[] a){
    show("simple",line(2,.19,4800,2000).solve()); show("source trop faible",line(2,.19,400,2000).solve()); show("ligne trop longue",line(8,.19,9000,3000).solve()); show("aucune charge",line(4,.19,400,0).solve());
    var c=line(4,.19,4800,1000); c.loads.add(new Load(2,1800,2640,5000)); show("appareil HT sur BT",c.solve());
    c=line(4,.19,4800,1000); c.sources.add(new Source(3,2400,50000)); show("source HT ajoutee",c.solve());
    c=line(5,.1,400,3000); c.sources.add(new Source(4,120,1600)); c.sources.add(new Source(2,120,900)); show("trois sources",c.solve());
    c=line(5,.1,4000,3000); c.sources.add(new Source(4,120,1600)); c.sources.add(new Source(2,120,900)); show("trois sources assez",c.solve());
    c=line(4,.1,4000,3000); c.lines.add(new Line(0,3,.1)); show("boucle",c.solve()); for(Line w:c.lines)System.out.printf(" %.1fA",w.amps); System.out.println();
    var g=new UraniumCircuit(1600); java.util.Random r=new java.util.Random(4); for(int i=1;i<1600;i++){g.lines.add(new Line(i,r.nextInt(i),.004*(4+r.nextInt(60)))); if(r.nextInt(12)==0)g.lines.add(new Line(i,r.nextInt(i),.1));} for(int i=0;i<1600;i+=4)g.loads.add(new Load(i,1800,2640,3000+r.nextInt(5000))); for(int i=0;i<9;i++)g.sources.add(new Source(r.nextInt(1600),2400,300000)); long t=System.nanoTime(); g.solve(); System.out.printf("1600 bornes %.1f ms%n",(System.nanoTime()-t)/1e6); for(int k=0;k<20;k++){g.volts=new double[1600]; for(Source s:g.sources){} } show("grand",g);
    t=System.nanoTime(); for(int k=0;k<200;k++)line(60,.05,9000,3000).solve(); System.out.printf("60 bornes %.2f ms%n",(System.nanoTime()-t)/2e8);
  }
}
