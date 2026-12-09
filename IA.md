TP 4, test 5 – Aide reçue pour configurer la clé Tavily dans IntelliJ

Problème rencontré :
En lançant TestAvecWeb, le programme s'arrêtait à la ligne 65 avec l'erreur apiKey cannot be null or blank. J'avais pourtant déjà essayé de configurer des variables d'environnement dans IntelliJ, mais la clé Tavily n'était pas trouvée au lancement.

Raison de l'utilisation de l'IA :
Je ne comprenais pas pourquoi le programme ne trouvait pas la clé après mon essai. J'ai copié le message d'erreur dans ChatGPT pour savoir où saisir la clé d'API dans IntelliJ et comment la rendre accessible à TestAvecWeb au lancement.

Prompt utilisé :
J'ai simplement collé la sortie de la console dans la conversation :

WARNING: A restricted method in java.lang.System has been called
WARNING: java.lang.System::load has been called by ai.onnxruntime.OnnxRuntime in an unnamed module (file:/C:/Users/genti/.m2/repository/com/microsoft/onnxruntime/onnxruntime/1.23.2/onnxruntime-1.23.2.jar)
WARNING: Use --enable-native-access=ALL-UNNAMED to avoid a warning for callers in this module
WARNING: Restricted methods will be blocked in a future release unless native access is enabled

22:43:31.608 INFO  [main] ai.djl.util.Platform - Found matching platform from: jar:file:/C:/Users/genti/.m2/repository/ai/djl/huggingface/tokenizers/0.40.0/tokenizers-0.40.0.jar!/native/lib/tokenizers.properties
Exception in thread "main" java.lang.IllegalArgumentException: apiKey cannot be null or blank
at dev.langchain4j.internal.Exceptions.illegalArgument(Exceptions.java:27)
at dev.langchain4j.internal.ValidationUtils.ensureNotBlank(ValidationUtils.java:204)
at dev.langchain4j.internal.ValidationUtils.ensureNotBlank(ValidationUtils.java:191)
at dev.langchain4j.web.search.tavily.TavilyWebSearchEngine.<init>(TavilyWebSearchEngine.java:75)
at dev.langchain4j.web.search.tavily.TavilyWebSearchEngine$TavilyWebSearchEngineBuilder.build(TavilyWebSearchEngine.java:219)
at ht.fds.mbds.moumni.TestAvecWeb.main(TestAvecWeb.java:65)

Réponse de l'IA :
ChatGPT m'a expliqué que TestAvecWeb ne recevait pas la clé Tavily : l'erreur apparaît à la ligne 65, quand TavilyWebSearchEngine lit System.getenv("TAVILY_API_KEY"), et l'avertissement ONNX au début du log n'a aucun rapport. Il m'a indiqué de corriger cela dans IntelliJ, sans modifier le code Java :

Copier ma clé API depuis mon compte Tavily.
Ouvrir Run → Edit Configurations… et sélectionner la configuration qui lance TestAvecWeb.
Ouvrir le champ Environment variables (via Modify options → Environment variables s'il est masqué).
Ajouter une entrée avec le nom exact TAVILY_API_KEY et ma clé comme valeur, sans guillemets, en gardant aussi ma variable GEMINI_KEY.
Cliquer sur Apply → OK, puis relancer TestAvecWeb.main().

Il m'a aussi conseillé de reposer la question « Quels sont les horaires d'ouverture du musée du Louvre le vendredi ? » et de garder le bloc Request: de l'exécution pour vérifier le contenu PDF + Web.

Ce que vous avez appris :
J'ai compris que System.getenv("TAVILY_API_KEY") lit une variable qui doit exister au moment où le programme démarre. Dans IntelliJ, il faut la définir dans la configuration qui lance précisément TestAvecWeb, avec le nom exact attendu par le code. Cela permet aussi de garder la clé hors du code Java. Après avoir relancé la classe, j'ai retrouvé dans le log des pages Web sur le Louvre en plus des passages du PDF.