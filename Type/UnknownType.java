package Type;
import java.util.HashMap;
import java.util.Map;

import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;

public class UnknownType extends Type {
    private String varName;
    private int varIndex;
    private static int newVariableCounter = 0;

    /**
     * Constructeur sans nom
     */
    public UnknownType(){
        this.varIndex = newVariableCounter++;
        this.varName = "#";
    }

    /**
     * Constructeur à partir d'un nom de variable et un numéro
     * @param s nom de variable
     * @param n numéro de la variable
     */
    public UnknownType(String s, int n)  {
        this.varName = s;        
        this.varIndex = n;
    }

    /**
     * Constructeur à partir d'un ParseTree (standardisation du nom de variable)
     * @param ctx ParseTree
     */
    public UnknownType(ParseTree ctx) {
        this.varName = ctx.getText();
        if (ctx instanceof TerminalNode) {
            this.varIndex = ((TerminalNode)ctx).getSymbol().getStartIndex();
        } else {
            if (ctx instanceof ParserRuleContext) {
                this.varIndex = ((ParserRuleContext)ctx).getStart().getStartIndex();
            }
            else {
                throw new Error("Illegal UnknownType construction");
            }
        }
    }

    /**
     * Getter du nom de variable de type
     * @return variable de type
     */
    public String getVarName() {
        return varName;
    }

    /**
     * Getter du numéro de variable de type
     * @return numéro de variable de type
     */
    public int getVarIndex() {
        return varIndex;
    }

    /**
     * Setter du numéro de variable de type
     * @param n numéro de variable de type
     */
    public void setVarIndex(int n) {
        this.varIndex = n;
    }

    @Override
    public Map<UnknownType, Type> unify(Type t) {
        //Si les deux types sont égaux, on renvoie une hashmap vide
        if(this.equals(t)){
            return new HashMap<>();
        }
        //Si t contient this, le type serait infini, ça provoque une erreur
        if(t.contains(this)){
            return null; 
        }
        //Sinon, on renvoie une hashmap : l'inconnue (this) -> sa valeur (t)
        HashMap<UnknownType, Type> res = new HashMap<>();
        res.put(this, t);
        return res;
    }

    @Override
    public Type substitute(UnknownType v, Type t) {
        //Si this est l'inconnue v, on renvoie t
        if(this.equals(v)){
            return t;
        }
        //Sinon, on renvoie this
        else{
            return this;
        }
    }

    @Override
    public boolean contains(UnknownType v) {
        return this.equals(v); //this contient v SSI ils sont de même type
    }

    @Override
    public boolean equals(Object t) {
        //Deux inconnues sont égales si elles ont le même nom et le même numéro
        if(!(t instanceof UnknownType)){
            return false;
        }
        UnknownType autre = (UnknownType) t;
        return ((autre.varName).equals(this.varName))&&(this.varIndex==autre.varIndex); //Appel à la méthode equals pour comparer des String
    }

    @Override
    public String toString() {
        return varName+"_"+varIndex;
    }

    

}
