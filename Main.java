import org.antlr.v4.runtime.*; //Classes CharStream, CharStreams et CommonTokenStream

public class Main {
    public static void main(String[] args) throws Exception {   
        /* 
        Compiler le compilateur (Java) : javac -cp antlr-4.13.0-complete.jar:. *.java Type/*.java
        Compiler un programme TCL : java -cp antlr-4.13.0-complete.jar:. Main "nom_du_fichier"
        args -> ce qu'on tape après "Main" dans le terminal = le nom du fichier
        throws Exception -> l'erreur remonte, Java arrête le programme et affiche le message    
         */
        //Lecture du fichier
        CharStream texte = CharStreams.fromFileName(args[0]); 
        //Le lexer découpe le texte en tokens selon les règles de grammarTCL.g4, un token par "mot" 
        grammarTCLLexer lexer = new grammarTCLLexer(texte); 
        /*
        Le lexer produit les tokens un par un, sans les garder en mémoire.
        Le CommonTokenStream les récupère et les range dans l'ordre,
        pour que le parser puisse lire le token courant et regarder les suivants avant de décider
        quelle règle de grammaire appliquer.
        */ 
        CommonTokenStream tokens = new CommonTokenStream(lexer); 
        //Crée le parser et le relie au flux de tokens
        grammarTCLParser parser = new grammarTCLParser(tokens);
        //Le parser lit les tokens, vérifie la syntaxe (grammarTCL.g4) et construit l'arbre syntaxique (renvoie la racine)
        grammarTCLParser.MainContext arbre = parser.main();
        //Vérifie l'absence d'erreur syntaxique
        if(parser.getNumberOfSyntaxErrors()>0){
            System.out.println("Erreur de syntaxe");
            System.exit(2);
        }
        //Affiche l'arbre syntaxique 
        System.out.println(arbre.toStringTree(parser));
    }
};
