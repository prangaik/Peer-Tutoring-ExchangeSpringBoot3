package edu.sst.peertutoringexchange;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.Instant;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class FinalProjectWorkflowIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    @Test
    void tutorAndLearnerWorkflowAndWrongTutorAreEnforced() throws Exception {
        String tutorToken=register("workflow-tutor@example.test","TUTOR");
        String learnerToken=register("workflow-learner@example.test","LEARNER");
        register("workflow-other-tutor@example.test","TUTOR");

        String slotBody="{\"startTime\":\""+Instant.now().plusSeconds(172800)+"\",\"endTime\":\""+Instant.now().plusSeconds(176400)+"\"}";
        MvcResult slotResult=mvc.perform(post("/api/final/slots").header("Authorization","Bearer "+tutorToken)
                        .contentType(MediaType.APPLICATION_JSON).content(slotBody))
                .andExpect(status().isCreated()).andReturn();
        JsonNode slot=mapper.readTree(slotResult.getResponse().getContentAsString());
        long slotId=slot.get("id").asLong();

        MvcResult requestResult=mvc.perform(post("/api/final/requests").header("Authorization","Bearer "+learnerToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"slotId\":"+slotId+",\"topic\":\"Java\"}"))
                .andExpect(status().isCreated()).andReturn();
        long requestId=mapper.readTree(requestResult.getResponse().getContentAsString()).get("id").asLong();

        mvc.perform(post("/api/final/requests/"+requestId+"/decision").header("Authorization","Bearer "+register("workflow-other-tutor2@example.test","TUTOR"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"accept\":true}"))
                .andExpect(status().isForbidden());
    }

    private String register(String email,String role) throws Exception {
        int at=email.indexOf('@');
        email=email.substring(0,at)+"-"+UUID.randomUUID()+email.substring(at);
        MvcResult result=mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\""+email+"\",\"password\":\"password\",\"role\":\""+role+"\"}"))
                .andExpect(status().isCreated()).andReturn();
        return mapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }
}
