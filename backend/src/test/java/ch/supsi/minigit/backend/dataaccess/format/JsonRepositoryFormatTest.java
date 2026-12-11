package ch.supsi.minigit.backend.dataaccess.format;

import ch.supsi.minigit.backend.business.RepositoryStore;
import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Branch;
import ch.supsi.minigit.backend.business.model.Commit;
import ch.supsi.minigit.backend.business.model.Repository;
import ch.supsi.minigit.backend.business.model.TextFile;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JsonRepositoryFormatTest {

    private static final Instant T0 = Instant.parse("2026-11-01T09:00:00Z");
    private static final Instant T1 = Instant.parse("2026-11-02T10:00:00Z");
    private static final Instant T2 = Instant.parse("2026-11-03T11:00:00Z");
    private static final Instant T3 = Instant.parse("2026-11-04T12:30:15.123456Z");

    private final JsonRepositoryFormat format = new JsonRepositoryFormat();
    private final ObjectMapper mapper = new ObjectMapper();

    private static TextFile file(String name, String content, Instant created) throws DomainException {
        TextFile file = new TextFile(name, Clock.fixed(created, ZoneOffset.UTC));
        file.setContent(content);
        return file;
    }

    // main: a.txt (committed), c.txt (removed, removal committed), d.txt (committed)
    // dev (current): a.txt edited and not committed, d.txt removed and not committed, e.txt committed, f.txt new
    private static Repository richRepository() throws DomainException {
        Repository repository = new Repository();
        Branch main = repository.getCurrentBranch();
        main.addFile(file("a.txt", "first\nline with \"quotes\" and unicode è ✓", T0));
        main.addFile(file("c.txt", "to remove", T0));
        main.addFile(file("d.txt", "kept for now", T0));
        main.commit("first", List.of("a.txt", "c.txt", "d.txt"), T1);
        main.removeFile("c.txt");
        main.commit("remove c", List.of("c.txt"), T2);

        Branch dev = repository.createBranch("dev");
        dev.findFile("a.txt").orElseThrow().setContent("edited on dev");
        dev.addFile(file("e.txt", "only on dev", T3));
        dev.commit("add e", List.of("e.txt"), T3);
        dev.removeFile("d.txt");
        dev.addFile(file("f.txt", "", T3));
        return repository;
    }

    private static void assertSameFile(TextFile expected, TextFile actual) {
        assertEquals(expected.getName(), actual.getName());
        assertEquals(expected.getContent(), actual.getContent());
        assertEquals(expected.getCommittedContent(), actual.getCommittedContent());
        assertEquals(expected.getLastModified(), actual.getLastModified());
        assertEquals(expected.getLastCommitDate(), actual.getLastCommitDate());
        assertEquals(expected.isDeleted(), actual.isDeleted());
        assertEquals(expected.getDeletionDate(), actual.getDeletionDate());
        assertEquals(expected.getState(), actual.getState());
    }

    private static void assertSameFiles(List<TextFile> expected, List<TextFile> actual) {
        assertEquals(expected.size(), actual.size());
        for (int i = 0; i < expected.size(); i++) {
            assertSameFile(expected.get(i), actual.get(i));
        }
    }

    private static void assertSameRepository(Repository expected, Repository actual) {
        assertEquals(expected.getCurrentBranch().getName(), actual.getCurrentBranch().getName());
        assertEquals(expected.getBranches().size(), actual.getBranches().size());
        for (int i = 0; i < expected.getBranches().size(); i++) {
            Branch e = expected.getBranches().get(i);
            Branch a = actual.getBranches().get(i);
            assertEquals(e.getName(), a.getName());
            assertSameFiles(new ArrayList<>(e.getAllFiles()), new ArrayList<>(a.getAllFiles()));
            assertEquals(e.getHistory().size(), a.getHistory().size());
            for (int c = 0; c < e.getHistory().size(); c++) {
                Commit ec = e.getHistory().get(c);
                Commit ac = a.getHistory().get(c);
                assertEquals(ec.getId(), ac.getId());
                assertEquals(ec.getMessage(), ac.getMessage());
                assertEquals(ec.getTimestamp(), ac.getTimestamp());
                assertSameFiles(ec.getFiles(), ac.getFiles());
            }
        }
    }

    private ObjectNode tree(Repository repository) throws Exception {
        return (ObjectNode) mapper.readTree(format.toJson(repository));
    }

    private DomainException refusal(String json) {
        return assertThrows(DomainException.class, () -> format.fromJson(json));
    }

    @Test
    void aNewRepositoryGoesToJsonAndBack() throws DomainException {
        Repository repository = new Repository();

        Repository read = format.fromJson(format.toJson(repository));

        assertSameRepository(repository, read);
    }

    @Test
    void aWholeRepositoryGoesToJsonAndBackWithEveryVersionAndDate() throws DomainException {
        Repository repository = richRepository();

        Repository read = format.fromJson(format.toJson(repository));

        assertSameRepository(repository, read);
        assertEquals("dev", read.getCurrentBranch().getName());
        assertEquals(List.of("a.txt", "c.txt", "d.txt"), read.getBranches().getFirst().getAllFiles().stream().map(TextFile::getName).toList());
    }

    @Test
    void theWritingIsStable() throws DomainException {
        String json = format.toJson(richRepository());

        assertEquals(json, format.toJson(format.fromJson(json)));
    }

    @Test
    void aReadRepositoryKeepsWorkingAsADomainRepository() throws DomainException {
        Repository read = format.fromJson(format.toJson(richRepository()));
        Branch dev = read.getCurrentBranch();

        dev.commit("more", List.of("a.txt", "f.txt", "d.txt"), T3.plusSeconds(1));

        assertFalse(dev.hasChangesToCommit());
        read.checkout("main");
        assertEquals(List.of("a.txt", "d.txt"), read.getCurrentBranch().getFiles().stream().map(TextFile::getName).toList());
    }

    @Test
    void theTextHasTheVersionAndIsoDatesAndLeavesTheAbsentValuesOut() throws Exception {
        ObjectNode root = tree(richRepository());
        JsonNode dev = root.at("/branches/1");
        JsonNode newFile = dev.at("/files/4");

        assertEquals(RepositoryDocument.CURRENT_VERSION, root.get("formatVersion").asInt());
        assertEquals("dev", root.get("currentBranch").asText());
        assertEquals("2026-11-04T12:30:15.123456Z", dev.at("/commits/2/timestamp").asText());
        assertEquals("f.txt", newFile.get("name").asText());
        assertTrue(newFile.get("lastModified").isTextual());
        assertFalse(newFile.has("committedContent"));
        assertFalse(newFile.has("lastCommitDate"));
        assertFalse(newFile.has("deletionDate"));
    }

    @Test
    void theTextIsIndentedForAHumanReader() throws DomainException {
        assertTrue(format.toJson(new Repository()).contains("\n  \"formatVersion\""));
    }

    @Test
    void toJsonNeedsARepository() {
        assertThrows(NullPointerException.class, () -> format.toJson(null));
    }

    @Test
    void fromJsonNeedsText() {
        assertThrows(NullPointerException.class, () -> format.fromJson(null));
    }

    @Test
    void fromJsonRefusesTextThatIsNotJsonOrNotComplete() throws DomainException {
        String valid = format.toJson(new Repository());
        String[] texts = {"", "  ", "not json", "[]", "{}", "null", "42", "{\"formatVersion\": 1",
                valid.substring(0, valid.length() / 2)};
        for (String text : texts) {
            DomainException e = refusal(text);

            assertEquals(RepositoryStore.INVALID_KEY, e.getMessageKey(), "text: [" + text + "]");
            assertEquals(List.of(), e.getParameters());
            assertNotNull(e.getCause(), "text: [" + text + "]");
        }
    }

    @Test
    void fromJsonKeepsTheErrorOfTheJsonParserAsTheCause() {
        DomainException e = refusal("not json");

        assertInstanceOf(JsonProcessingException.class, e.getCause());
    }

    @Test
    void fromJsonRefusesTextAfterTheDocument() throws DomainException {
        String valid = format.toJson(new Repository());

        assertEquals(RepositoryStore.INVALID_KEY, refusal(valid + " garbage").getMessageKey());
        assertEquals(RepositoryStore.INVALID_KEY, refusal(valid + valid).getMessageKey());
    }

    @Test
    void fromJsonRefusesAnUnknownPropertyAndAWrongType() throws Exception {
        ObjectNode unknown = tree(new Repository());
        unknown.put("extra", true);
        ObjectNode wrongType = tree(new Repository());
        wrongType.put("branches", "main");
        ObjectNode badDate = tree(richRepository());
        ((ObjectNode) badDate.at("/branches/0/files/0")).put("lastModified", "yesterday");

        for (ObjectNode node : List.of(unknown, wrongType, badDate)) {
            assertEquals(RepositoryStore.INVALID_KEY, refusal(mapper.writeValueAsString(node)).getMessageKey());
        }
    }

    @Test
    void fromJsonRefusesAVersionThatIsMissingOrNotSupported() throws Exception {
        ObjectNode missing = tree(new Repository());
        missing.remove("formatVersion");
        ObjectNode newer = tree(new Repository());
        newer.put("formatVersion", RepositoryDocument.CURRENT_VERSION + 1);

        assertEquals(RepositoryStore.INVALID_KEY, refusal(mapper.writeValueAsString(missing)).getMessageKey());
        assertEquals(RepositoryStore.INVALID_KEY, refusal(mapper.writeValueAsString(newer)).getMessageKey());
    }

    @Test
    void fromJsonKeepsTheRefusalOfTheDomainAsTheCause() throws Exception {
        ObjectNode unknownCurrent = tree(new Repository());
        unknownCurrent.put("currentBranch", "nope");

        DomainException e = refusal(mapper.writeValueAsString(unknownCurrent));

        DomainException cause = assertInstanceOf(DomainException.class, e.getCause());
        assertEquals("error.branch.unknown", cause.getMessageKey());
        assertEquals(List.of("nope"), cause.getParameters());
    }

    @Test
    void fromJsonTurnsTheRefusalOfTheDomainIntoTheKeyOfTheFormat() throws Exception {
        ObjectNode unknownCurrent = tree(new Repository());
        unknownCurrent.put("currentBranch", "nope");
        ObjectNode badFileName = tree(richRepository());
        ((ObjectNode) badFileName.at("/branches/0/files/0")).put("name", "../a.txt");
        ObjectNode impossibleFile = tree(richRepository());
        ((ObjectNode) impossibleFile.at("/branches/0/files/0")).remove("lastCommitDate");

        for (ObjectNode node : List.of(unknownCurrent, badFileName, impossibleFile)) {
            DomainException e = refusal(mapper.writeValueAsString(node));

            assertEquals(RepositoryStore.INVALID_KEY, e.getMessageKey());
            assertEquals(List.of(), e.getParameters());
        }
    }
}