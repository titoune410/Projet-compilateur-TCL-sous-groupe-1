package Type;
import java.util.HashMap;
import java.util.Map;

public class ArrayType extends Type{
    private Type tabType;
    
    /**
     * Constructeur
     * @param t type des éléments du tableau
     */
    public ArrayType(Type t) {
        this.tabType = t;
    }

    /**
     * Getter du type des éléments du tableau
     * @return type des éléments du tableau
     */
    public Type getTabType() {
       return tabType;
    }

    @Override
    public Map<UnknownType, Type> unify(Type t) {
        //Si t est aussi un tableau, on unifie les types des éléments
        if(t instanceof ArrayType){
            ArrayType autre = (ArrayType) t; 
            return (this.tabType).unify(autre.tabType);
        }
        //Si t est une inconnue, on utilise la méthode unify sur t
        if(t instanceof UnknownType){
            return t.unify(this);
        }
        //Sinon, t est un type primitif (int ou bool) ou une fonction, erreur
        return null;
    }

    @Override
    public Type substitute(UnknownType v, Type t) {
        //On identifie v dans this puis on remplace v par t
        Type nouveau = (this.tabType).substitute(v, t);
        return new ArrayType(nouveau); 
    }

    @Override
    public boolean contains(UnknownType v) {
        return this.tabType.contains(v); //On isole le type de this et on effectue des appels récursifs
    }

    @Override
    public boolean equals(Object t) {
        //Deux tableaux sont égaux si leurs éléments sont du même type
        if(!(t instanceof ArrayType)){
            return false;
        }
        ArrayType autre = (ArrayType) t;
        return (this.tabType).equals(autre.tabType); //Appel à la méthode equals pour comparer des String
    }

    @Override
    public String toString() {
        return tabType.toString()+"[]"; //tabType est le type d'élément du tableau
    }

    
}
