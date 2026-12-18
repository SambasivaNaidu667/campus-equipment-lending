package edu.sst.campusequipmentlending;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:file:./target/test-db/campus",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class CampusEquipmentLendingApplicationTests {

    private static final String PROFILES = "/api/profiles";
    private static final String LISTINGS = "/api/listings";
    private static final String DESK = """
            {"deskName":"Media","email":"media@example.org","equipmentSummary":"Cameras",
             "supportedCategories":["Video"]}
            """;
    private static final String ITEM = """
            {"assetName":"Camera","description":"DSLR","categories":["Photo"],"ownerId":%d}
            """;

    private MockMvc mvc;

    @BeforeEach
    void setUp(@Autowired WebApplicationContext context, @Autowired EquipmentItemRepository items,
               @Autowired LendingDeskProfileRepository profiles) {
        items.deleteAll();
        profiles.deleteAll();
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void emptyListsAndMissingRecordsHaveDifferentResponses() throws Exception {
        for (String path : new String[]{PROFILES, LISTINGS}) {
            mvc.perform(get(path)).andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
            mvc.perform(get(path + "/99999")).andExpect(status().isNotFound());
        }
        mvc.perform(get(LISTINGS + "/by-owner/99999")).andExpect(status().isNotFound());
        int owner = create(PROFILES, DESK);
        mvc.perform(get(LISTINGS + "/by-owner/{id}", owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void profileReplacementAndPatchPreserveIdentity() throws Exception {
        int id = create(PROFILES, DESK);
        String path = PROFILES + "/" + id;
        String replacement = """
                {"deskName":"Media Lab Lending Desk","email":"lab@example.org",
                 "equipmentSummary":"Tripods","supportedCategories":["Photo","PHOTO"]}
                """;
        mvc.perform(put(path).contentType(APPLICATION_JSON).content(replacement))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id));
        mvc.perform(put(path).contentType(APPLICATION_JSON).content(DESK.replace("\"Media\"", "null")))
                .andExpect(status().isBadRequest());
        mvc.perform(patch(path).contentType(APPLICATION_JSON).content("""
                {"deskName":null,"equipmentSummary":null,"supportedCategories":null}
                """)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id));
        mvc.perform(get(PROFILES + "/search").param("tag", "photo"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(id))
                .andExpect(jsonPath("$[0].deskName").value("Media Lab Lending Desk"))
                .andExpect(jsonPath("$[0].email").value("lab@example.org"))
                .andExpect(jsonPath("$[0].equipmentSummary").value("Tripods"))
                .andExpect(jsonPath("$[0].supportedCategories.length()").value(2));
    }

    @Test
    void itemReplacementAndPatchPreserveIdentity() throws Exception {
        int owner = create(PROFILES, DESK);
        int other = create(PROFILES, DESK.replace("media@", "lab@"));
        int id = create(LISTINGS, ITEM.formatted(owner));
        String path = LISTINGS + "/" + id;
        mvc.perform(put(path).contentType(APPLICATION_JSON).content("""
                {"assetName":"Camera CAM-014","description":"4K","categories":["Film","FILM"],"ownerId":%d}
                """.formatted(other))).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id));
        mvc.perform(put(path).contentType(APPLICATION_JSON).content(ITEM.formatted(99999)))
                .andExpect(status().isNotFound());
        mvc.perform(patch(path).contentType(APPLICATION_JSON).content("""
                {"ownerId":null,"categories":null,"assetName":null}
                """)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id));
        mvc.perform(get(LISTINGS + "/search").param("tag", "film"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(id))
                .andExpect(jsonPath("$[0].assetName").value("Camera CAM-014"))
                .andExpect(jsonPath("$[0].description").value("4K"))
                .andExpect(jsonPath("$[0].categories.length()").value(2))
                .andExpect(jsonPath("$[0].ownerId").value(other));
    }

    @Test
    void profilesSupportFullAndPartialUpdatesAndExactTagSearch() throws Exception {
        int id = create(PROFILES, DESK);
        mvc.perform(put(PROFILES + "/{id}", id).contentType(APPLICATION_JSON)
                        .content(DESK.replace("Media", "Film")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.deskName").value("Film"));
        mvc.perform(patch(PROFILES + "/{id}", id).contentType(APPLICATION_JSON)
                        .content("""
                                {"supportedCategories":["Film Gear"]}
                                """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.deskName").value("Film"));
        mvc.perform(get(PROFILES + "/{id}", id))
                .andExpect(status().isOk()).andExpect(jsonPath("$.supportedCategories[0]").value("Film Gear"));
        mvc.perform(get(PROFILES)).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").exists());
        mvc.perform(get(PROFILES + "/search").param("tag", "FILM gear"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(id));
        mvc.perform(get(PROFILES + "/search").param("tag", "Film"))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void listingsPersistUpdatesAndCanMoveBetweenDesks() throws Exception {
        int owner = create(PROFILES, DESK.replace("media@", "first@"));
        int other = create(PROFILES, DESK.replace("media@", "second@"));
        int id = create(LISTINGS, ITEM.formatted(owner));
        mvc.perform(put(LISTINGS + "/{id}", id).contentType(APPLICATION_JSON)
                        .content(ITEM.formatted(owner).replace("DSLR", "Mirrorless")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.description").value("Mirrorless"));
        mvc.perform(patch(LISTINGS + "/{id}", id).contentType(APPLICATION_JSON)
                        .content("{\"ownerId\":" + other + "}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.description").value("Mirrorless"));
        mvc.perform(get(LISTINGS + "/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.ownerId").value(other)).andExpect(jsonPath("$.owner").doesNotExist());
        mvc.perform(get(LISTINGS)).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(id));
        mvc.perform(get(LISTINGS + "/by-owner/{ownerId}", owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
        mvc.perform(get(LISTINGS + "/by-owner/{ownerId}", other))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(id));
        mvc.perform(get(LISTINGS + "/search").param("tag", "pHOTO"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(id));
        mvc.perform(get(LISTINGS + "/search").param("tag", "pho"))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void rejectsDuplicateEmailInvalidBodiesAndMissingOwner() throws Exception {
        create(PROFILES, DESK.replace("media@", "unique@"));
        mvc.perform(post(PROFILES).contentType(APPLICATION_JSON).content(DESK.replace("media@", "UNIQUE@")))
                .andExpect(status().isConflict());
        mvc.perform(post(PROFILES).contentType(APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post(LISTINGS).contentType(APPLICATION_JSON).content(ITEM.formatted(99999)))
                .andExpect(status().isNotFound());
        mvc.perform(patch(LISTINGS + "/1").contentType(APPLICATION_JSON).content("{\"assetName\":\" \"}"))
                .andExpect(status().isBadRequest());
    }

    private int create(String path, String body) throws Exception {
        String json = mvc.perform(post(path).contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(json, "$.id");
    }
}
