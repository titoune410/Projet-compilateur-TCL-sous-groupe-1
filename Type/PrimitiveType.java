package Type;
import java.util.HashMap;
import java.util.Map;

public  class PrimitiveType extends Type {
    private Type.Base type; 
    
    /**
     * Constructeur
     * @param type type de base
     */
    public PrimitiveType(Type.Base type) {
        this.type = type;
    }

    /**
     * Getter du type
     * @return type
     */
    public Type.Base getType() {
        return type;
    }

    @Override
    public Map<UnknownType, Type> unify(Type t) {
        //Si les deux types sont égaux, on renvoie une hashmap vide (rien à remplacer)
        if(this.equals(t)){
            return new HashMap<>();
        }
        //Si t est une inconnue, on renvoie une hashmap : l'inconnue (t) -> sa valeur (this)
        if(t instanceof UnknownType){
            HashMap<UnknownType, Type> res = new HashMap<>();
            res.put((UnknownType) t, this);
            return res;
        }
        //Sinon, t est un autre type primitif (fonction ou tableau) et ne pourra donc jamais être égal à this (int ou bool)
        return null;
    }

    @Override
    public Type substitute(UnknownType v, Type t) {
        return this; //Aucune inconnues à remplacer
    }

    @Override
    public boolean contains(UnknownType v) {
        return false; //Car int et bool ne sont pas construit à partir d'autres type, ils ne "contiennent" rien
    }

    @Override
    public boolean equals(Object t) {
        if(!(t instanceof PrimitiveType)){ //Si t n'appartient pas à PrimitiveType, instanceof renvoie false, égalité impossible
            return false;
        }
        PrimitiveType autre = (PrimitiveType) t; //On cast t
        return this.type==autre.type;
    }

    @Override
    public String toString() {
        if(type==Type.Base.INT){
            return "int";
        }
        return "bool";  
    }

}
