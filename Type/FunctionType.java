package Type;
import java.util.ArrayList;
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

    @Override
    public Map<UnknownType, Type> unify(Type t) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'unify'");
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
