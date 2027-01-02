import java.util.HashMap;
import java.util.Map;

import Type.ArrayType;

import Type.PrimitiveType; 

import org.antlr.v4.runtime.tree.AbstractParseTreeVisitor;

import Type.Type;
import Type.UnknownType;

public class TyperVisitor extends AbstractParseTreeVisitor<Type> implements grammarTCLVisitor<Type> {

    private Map<UnknownType,Type> types = new HashMap<UnknownType,Type>();

    public Map<UnknownType, Type> getTypes() {
        return types;
    }

    @Override
    public Type visitNegation(grammarTCLParser.NegationContext ctx) {
        Type t = visit(ctx.expr());                             // Calcule le type de expr dans !expr
        Type boolType = new PrimitiveType(Type.Base.BOOL);      // Crée le type attendu : bool
        Map<UnknownType, Type> subst = t.unify(boolType);       // Vérifie que t est compatible avec bool
        if (subst == null) {                                    // null = incompatible (ex: !5)
            throw new RuntimeException("Erreur : bool attendu après '!'");
        }
        for (Map.Entry<UnknownType, Type> e : types.entrySet()) { // Met à jour les variables déjà connues
            e.setValue(e.getValue().substituteAll(subst));    // Applique la nouvelle substitution
        }
        return boolType;                                        // Le résultat de !expr est bool
    }

    @Override
    public Type visitComparison(grammarTCLParser.ComparisonContext ctx) {
        Type left = visit(ctx.expr(0));                         // Calcule le type à gauche de <, <=, >, >=
        Type right = visit(ctx.expr(1));                        // Calcule le type à droite
        Type intType = new PrimitiveType(Type.Base.INT);        // Les comparaisons ne s'appliquent qu'à des int

        Map<UnknownType, Type> s1 = left.unify(intType);        // Unifie la gauche avec int
        if (s1 == null) {                                       // Si impossible -> erreur
            throw new RuntimeException("Erreur : int attendu à gauche de la comparaison");
        }
        for (Map.Entry<UnknownType, Type> e : types.entrySet()) { // Met à jour types avec s1
            e.setValue(e.getValue().substituteAll(s1));
        }

        right = right.substituteAll(s1);                        // Applique s1 à droite
        Map<UnknownType, Type> s2 = right.unify(intType);       // Unifie la droite avec int
        if (s2 == null) {                                       // Si impossible -> erreur
            throw new RuntimeException("Erreur : int attendu à droite de la comparaison");
        }
        for (Map.Entry<UnknownType, Type> e : types.entrySet()) { // Met à jour types avec s2
            e.setValue(e.getValue().substituteAll(s2));
        }
        return new PrimitiveType(Type.Base.BOOL);               // Une comparaison renvoie toujours bool
    }

    @Override
    public Type visitOr(grammarTCLParser.OrContext ctx) {
        Type left = visit(ctx.expr(0));                         // Calcule le type à gauche de ||
        Type right = visit(ctx.expr(1));                        // Calcule le type à droite de ||
        Type boolType = new PrimitiveType(Type.Base.BOOL);      // Les deux côtés doivent être bool

        Map<UnknownType, Type> s1 = left.unify(boolType);       // Unifie la gauche avec bool
        if (s1 == null) {                                       // Si impossible -> erreur
            throw new RuntimeException("Erreur : bool attendu à gauche de ||");
        }
        for (Map.Entry<UnknownType, Type> e : types.entrySet()) { // Met à jour types avec s1
            e.setValue(e.getValue().substituteAll(s1));
        }

        right = right.substituteAll(s1);                        // Applique s1 à droite
        Map<UnknownType, Type> s2 = right.unify(boolType);      // Unifie la droite avec bool
        if (s2 == null) {                                       // Si impossible -> erreur
            throw new RuntimeException("Erreur : bool attendu à droite de ||");
        }
        for (Map.Entry<UnknownType, Type> e : types.entrySet()) { // Met à jour types avec s2
            e.setValue(e.getValue().substituteAll(s2));
        }
        return boolType;                                        // Le résultat de || est bool
    }

    @Override
    public Type visitOpposite(grammarTCLParser.OppositeContext ctx) {
        Type t = visit(ctx.expr());                             // Calcule le type de expr dans -expr
        Type intType = new PrimitiveType(Type.Base.INT);        // Crée le type attendu : int
        Map<UnknownType, Type> subst = t.unify(intType);        // Vérifie que t est compatible avec int
        if (subst == null) {                                    // null = incompatible (ex: -true)
            throw new RuntimeException("Erreur : int attendu après '-'");
        }
        for (Map.Entry<UnknownType, Type> e : types.entrySet()) { // Met à jour les variables déjà connues
            e.setValue(e.getValue().substituteAll(subst));    // Applique la nouvelle substitution
        }
        return intType;                                         // Le résultat de -expr est int
    }

    @Override
    public Type visitInteger(grammarTCLParser.IntegerContext ctx) {
        //Un entier, peu importe sa valeur, est toujours de type int
        return new PrimitiveType(Type.Base.INT);
    }

    @Override
    public Type visitTab_access(grammarTCLParser.Tab_accessContext ctx) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visitTab_access'");
    }

    @Override
    public Type visitBrackets(grammarTCLParser.BracketsContext ctx) {
        //On regarde ce qu'il y'a entre les parenthèses et on appelle la méthode visit
        return visit(ctx.expr());
    }

    @Override
    public Type visitCall(grammarTCLParser.CallContext ctx) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visitCall'");
    }

    @Override
    public Type visitBoolean(grammarTCLParser.BooleanContext ctx) {
        //Un booléen (true ou false) est toujours de type bool
        return new PrimitiveType(Type.Base.BOOL);
    }

    @Override
    public Type visitAnd(grammarTCLParser.AndContext ctx) {
        Type left = visit(ctx.expr(0));                         // Calcule le type à gauche de &&
        Type right = visit(ctx.expr(1));                        // Calcule le type à droite de &&
        Type boolType = new PrimitiveType(Type.Base.BOOL);      // Les deux côtés doivent être bool

        Map<UnknownType, Type> s1 = left.unify(boolType);       // Unifie la gauche avec bool
        if (s1 == null) {                                       // Si impossible -> erreur
            throw new RuntimeException("Erreur : bool attendu à gauche de &&");
        }
        for (Map.Entry<UnknownType, Type> e : types.entrySet()) { // Met à jour types avec s1
            e.setValue(e.getValue().substituteAll(s1));
        }

        right = right.substituteAll(s1);                        // Applique s1 à droite
        Map<UnknownType, Type> s2 = right.unify(boolType);      // Unifie la droite avec bool
        if (s2 == null) {                                       // Si impossible -> erreur
            throw new RuntimeException("Erreur : bool attendu à droite de &&");
        }
        for (Map.Entry<UnknownType, Type> e : types.entrySet()) { // Met à jour types avec s2
            e.setValue(e.getValue().substituteAll(s2));
        }
        return boolType;                                        // Le résultat de && est bool
    }

    @Override
    public Type visitVariable(grammarTCLParser.VariableContext ctx) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visitVariable'");
    }

    @Override
    public Type visitMultiplication(grammarTCLParser.MultiplicationContext ctx) {
        Type left = visit(ctx.expr(0));                         // Calcule le type à gauche de *, / ou %
        Type right = visit(ctx.expr(1));                        // Calcule le type à droite de *, / ou %
        Type intType = new PrimitiveType(Type.Base.INT);        // Crée le type attendu : int

        Map<UnknownType, Type> s1 = left.unify(intType);        // Unifie la gauche avec int
        if (s1 == null) {                                       // Si impossible -> erreur de typage
            throw new RuntimeException("Erreur : int attendu à gauche de * / %");
        }
        for (Map.Entry<UnknownType, Type> e : types.entrySet()) { // Met à jour la map types avec s1
            e.setValue(e.getValue().substituteAll(s1));
        }

        right = right.substituteAll(s1);                        // Applique s1 à droite (si même variable auto)
        Map<UnknownType, Type> s2 = right.unify(intType);       // Unifie la droite avec int
        if (s2 == null) {                                       // Si impossible -> erreur de typage
            throw new RuntimeException("Erreur : int attendu à droite de * / %");
        }
        for (Map.Entry<UnknownType, Type> e : types.entrySet()) { // Met à jour la map types avec s2
            e.setValue(e.getValue().substituteAll(s2));
        }
        return intType;                                         // Le résultat est toujours int
    }

    @Override
    public Type visitEquality(grammarTCLParser.EqualityContext ctx) {
        Type left = visit(ctx.expr(0));                         // Calcule le type à gauche de == ou !=
        Type right = visit(ctx.expr(1));                        // Calcule le type à droite
        Map<UnknownType, Type> subst = left.unify(right);       // Les 2 côtés doivent avoir le même type
        if (subst == null) {                                    // Si types différents (ex: 1 == true) -> erreur
            throw new RuntimeException("Erreur : impossible de comparer " + left + " et " + right);
        }
        for (Map.Entry<UnknownType, Type> e : types.entrySet()) { // Met à jour types avec les substitutions
            e.setValue(e.getValue().substituteAll(subst));
        }
        return new PrimitiveType(Type.Base.BOOL);               // == et != renvoient toujours bool
    }

    @Override
    public Type visitTab_initialization(grammarTCLParser.Tab_initializationContext ctx) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visitTab_initialization'");
    }

    @Override
    public Type visitAddition(grammarTCLParser.AdditionContext ctx) {
        Type left = visit(ctx.expr(0));                         // Calcule le type à gauche de + ou -
        Type right = visit(ctx.expr(1));                        // Calcule le type à droite de + ou -
        Type intType = new PrimitiveType(Type.Base.INT);        // Crée le type attendu : int

        Map<UnknownType, Type> s1 = left.unify(intType);        // Unifie la gauche avec int
        if (s1 == null) {                                       // Si impossible -> erreur
            throw new RuntimeException("Erreur : int attendu à gauche de + / -");
        }
        for (Map.Entry<UnknownType, Type> e : types.entrySet()) { // Met à jour types avec s1
            e.setValue(e.getValue().substituteAll(s1));
        }

        right = right.substituteAll(s1);                        // Applique s1 à droite
        Map<UnknownType, Type> s2 = right.unify(intType);       // Unifie la droite avec int
        if (s2 == null) {                                       // Si impossible -> erreur
            throw new RuntimeException("Erreur : int attendu à droite de + / -");
        }
        for (Map.Entry<UnknownType, Type> e : types.entrySet()) { // Met à jour types avec s2
            e.setValue(e.getValue().substituteAll(s2));
        }
        return intType;                                         // Le résultat est toujours int
    }

    @Override
    public Type visitBase_type(grammarTCLParser.Base_typeContext ctx) {
        //On récupère le type écrit au début
        String type = ctx.BASE_TYPE().getText();
        //Si c'est un entier, on renvoie int
        if(type.equals("int")){
            return new PrimitiveType(Type.Base.INT);
        }
        //Si c'est un booléen, on renvoie bool
        if(type.equals("bool")){
            return new PrimitiveType(Type.Base.BOOL);
        }
        //Sinon, c'est une inconnue
        return new UnknownType();
    }

    @Override
    public Type visitTab_type(grammarTCLParser.Tab_typeContext ctx) {
        //On récupère le type d'éléments du tableau
        Type elements = visit(ctx.type());
        //On en fait un nouveau tableau de ce même type
        return new ArrayType(elements);
    }

    @Override
    public Type visitDeclaration(grammarTCLParser.DeclarationContext ctx) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visitDeclaration'");
    }

    @Override
    public Type visitPrint(grammarTCLParser.PrintContext ctx) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visitPrint'");
    }

    @Override
    public Type visitAssignment(grammarTCLParser.AssignmentContext ctx) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visitAssignment'");
    }

    @Override
    public Type visitBlock(grammarTCLParser.BlockContext ctx) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visitBlock'");
    }

    @Override
    public Type visitIf(grammarTCLParser.IfContext ctx) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visitIf'");
    }

    @Override
    public Type visitWhile(grammarTCLParser.WhileContext ctx) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visitWhile'");
    }

    @Override
    public Type visitFor(grammarTCLParser.ForContext ctx) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visitFor'");
    }

    @Override
    public Type visitReturn(grammarTCLParser.ReturnContext ctx) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visitReturn'");
    }

    @Override
    public Type visitCore_fct(grammarTCLParser.Core_fctContext ctx) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visitCore_fct'");
    }

    @Override
    public Type visitDecl_fct(grammarTCLParser.Decl_fctContext ctx) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visitDecl_fct'");
    }

    @Override
    public Type visitMain(grammarTCLParser.MainContext ctx) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visitMain'");
    }

    
}
