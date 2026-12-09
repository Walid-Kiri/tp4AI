package ht.fds.mbds.moumni;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.loader.ClassPathDocumentLoader;
import dev.langchain4j.data.document.parser.apache.tika.ApacheTikaDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.model.google.genai.GoogleGenAiChatModel;
import dev.langchain4j.rag.DefaultRetrievalAugmentor;
import dev.langchain4j.rag.RetrievalAugmentor;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.rag.query.router.LanguageModelQueryRouter;
import dev.langchain4j.rag.query.router.QueryRouter;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class TestRoutage {

    public static void main(String[] args) {
        ChatModel modele = GoogleGenAiChatModel.builder()
                .apiKey(System.getenv("GEMINI_KEY"))
                .modelName("gemini-3.5-flash-lite")
                .logRequestsAndResponses(true)
                .build();

        EmbeddingModel modeleEmbeddings = new AllMiniLmL6V2EmbeddingModel();

        EmbeddingStore<TextSegment> magasinCours =
                ingererDocument("rag.pdf", modeleEmbeddings);
        EmbeddingStore<TextSegment> magasinTeletravail =
                ingererDocument("teletravail.txt", modeleEmbeddings);

        ContentRetriever recuperateurCours =
                creerRecuperateur(magasinCours, modeleEmbeddings);
        ContentRetriever recuperateurTeletravail =
                creerRecuperateur(magasinTeletravail, modeleEmbeddings);

        Map<ContentRetriever, String> descriptions = new HashMap<>();
        descriptions.put(recuperateurCours,
                "Support de cours sur le fine-tuning et le RAG avec LangChain4j.");
        descriptions.put(recuperateurTeletravail,
                "Règles de télétravail : nombre de jours autorisés et délai pour faire une demande.");

        QueryRouter queryRouter = new LanguageModelQueryRouter(modele, descriptions);

        RetrievalAugmentor retrievalAugmentor = DefaultRetrievalAugmentor.builder()
                .queryRouter(queryRouter)
                .build();

        Assistant assistant = AiServices.builder(Assistant.class)
                .chatModel(modele)
                .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
                .retrievalAugmentor(retrievalAugmentor)
                .build();

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.println("==================================================");
                System.out.println("Posez votre question : ");
                String question = scanner.nextLine();
                if (question.isBlank()) {
                    continue;
                }
                System.out.println("==================================================");
                if ("fin".equalsIgnoreCase(question)) {
                    break;
                }
                String reponse = assistant.chat(question);
                System.out.println("Assistant : " + reponse);
                System.out.println("==================================================");
            }
        }
    }

    private static EmbeddingStore<TextSegment> ingererDocument(
            String nomDocument, EmbeddingModel modeleEmbeddings) {
        Document document = ClassPathDocumentLoader.loadDocument(
                nomDocument, new ApacheTikaDocumentParser());

        DocumentSplitter splitter = DocumentSplitters.recursive(300, 20);
        List<TextSegment> segments = splitter.split(document);
        List<Embedding> embeddings = modeleEmbeddings.embedAll(segments).content();

        EmbeddingStore<TextSegment> magasin = new InMemoryEmbeddingStore<>();
        magasin.addAll(embeddings, segments);
        return magasin;
    }

    private static ContentRetriever creerRecuperateur(
            EmbeddingStore<TextSegment> magasin, EmbeddingModel modeleEmbeddings) {
        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(magasin)
                .embeddingModel(modeleEmbeddings)
                .maxResults(2)
                .minScore(0.5)
                .build();
    }
}