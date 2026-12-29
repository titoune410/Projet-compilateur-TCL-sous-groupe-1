package Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class FunctionType extends Type {
    private Type returnType;
    private ArrayList<Type> argsTypes;
    
    /**
     * Constructeur
     * @param returnType type de retour
     * @param argsTypes liste des types des arguments
     */
    public FunctionType(Type returnType, ArrayList<Type> argsTypes) {
        this.returnType = returnType;
        this.argsTypes = argsTypes;
    }

    /**
     * Getter du type de retour
     * @return type de retour
     */
    public Type getReturnType() {
        return returnType;
    }

    /**
     * Getter du type du i-eme argument
     * @param i entier
     * @return type du i-eme argument
     */
    public Type getArgsType(int i) {
        return argsTypes.get(i);
    }

    /**
     * Getter du nombre d'arguments
     * @return nombre d'arguments
     */
    public int getNbArgs() {
        return argsTypes.size();
    }

    //Rajoutons une méthode d'aide qui applique à x tous les remplacements de la map
    private Type appliquer(Map<UnknownType, Type> map, Type x){
        for(UnknownType v : map.keySet()){
            x = x.substitute(v, map.get(v)); 
        }
        return x;
    }

    //Une autre méthode d'aide qui ajoute les remplacements de m dans res
    private void ajouter(Map<UnknownType, Type> res, Map<UnknownType, Type> m) {
        //On met d'abord à jour les anciennes valeurs avec ce qu'on vient d'apprendre
        for (UnknownType v : res.keySet()) {
            res.put(v, appliquer(m, res.get(v)));
        }
        //Puis on ajoute les nouveaux remplacements
        res.putAll(m);
    }

    @Override
    public Map<UnknownType, Type> unify(Type t) {
        //Si t est une inconnue, c'est elle qui fait le travail
        if(t instanceof UnknownType){
            return t.unify(this);
        }
        //Si t est un type primitif (int ou bool) ou un tableau, c'est impossible
        if(!(t instanceof FunctionType)){
            return null; 
        }
        FunctionType autre = (FunctionType) t; 
        //Si le nombre d'arguments n'est pas le même, c'est impossible
        if(this.getNbArgs()!=autre.getNbArgs()){
            return null;
        }
        //On rassemble tous les remplacements trouvés dans res
        Map<UnknownType, Type> res = new HashMap<>();
        for(int i=0; i<this.getNbArgs(); i++){
            //On applique d'abord ce qu'on sait déjà
            Type a = appliquer(res, this.getArgsType(i));
            Type b = appliquer(res, autre.getArgsType(i));
            Map<UnknownType, Type> m = a.unify(b);
            if (m == null) {
                return null;
            }
            ajouter(res, m);
        }
        //Même chose pour les types de retour
        Type a = appliquer(res, this.returnType);
        Type b = appliquer(res, autre.returnType);
        Map<UnknownType, Type> m = a.unify(b);
        if (m == null) {
            return null;
        }
        ajouter(res, m);
        return res;
    }

    @Override
    public Type substitute(UnknownType v, Type t) {
        ArrayList<Type> nouveauxArgs = new ArrayList<>(); 
        for(int i=0; i<this.getNbArgs(); i++){
            //On remplace v par t dans this et on l'ajoute à la nouvelle liste d'arguments
            nouveauxArgs.add((this.getArgsType(i)).substitute(v, t));
        }
        Type nouveau = new FunctionType((this.returnType).substitute(v, t), nouveauxArgs);
        return nouveau; 
    }

    @Override
    public boolean contains(UnknownType v) {
        for(int i=0; i<this.getNbArgs(); i++){
            if((this.getArgsType(i)).contains(v)){
                return true;
            }
        }
        return (this.returnType).contains(v); 
    }

    @Override
    public boolean equals(Object t) {
        //Deux fonctions sont égales si elles ont le même nombre d'arguments, les mêmes types d'arguments dans le même ordre, et le même type de retour
        if(!(t instanceof FunctionType)){
            return false;
        }
        FunctionType autre = (FunctionType) t;
        if(this.getNbArgs()!=autre.getNbArgs()){
            return false;
        }
        for(int i=0; i<this.getNbArgs(); i++){
            if(!((this.getArgsType(i)).equals(autre.getArgsType(i)))){ //Appel à la méthode equals pour comparer deux String
                return false;
            }
        }
        return (this.getReturnType()).equals(autre.getReturnType());
    }

    @Override
    public String toString() {
        String rep = "(";
        for(int i=0; i<getNbArgs(); i++){
            if(i==0){
                rep = rep+getArgsType(i);
            }
            else{
                rep = rep+","+getArgsType(i);
            }
        }
        return rep+")->"+returnType;
    }

}
