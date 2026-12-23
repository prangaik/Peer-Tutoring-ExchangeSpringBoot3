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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ConcurrentSlotConfirmationIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    @Test
    void exactlyOnePendingRequestCanBeConfirmedForTheSlot() throws Exception {
        String tutorToken=register("concurrent-tutor-"+UUID.randomUUID(),"TUTOR");
        String learnerToken1=register("concurrent-learner1-"+UUID.randomUUID(),"LEARNER");
        String learnerToken2=register("concurrent-learner2-"+UUID.randomUUID(),"LEARNER");

        String slotBody="{\"startTime\":\""+Instant.now().plusSeconds(172800)+"\",\"endTime\":\""+Instant.now().plusSeconds(176400)+"\"}";
        MvcResult slotResult=mvc.perform(post("/api/final/slots").header("Authorization","Bearer "+tutorToken)
                .contentType(MediaType.APPLICATION_JSON).content(slotBody)).andExpect(status().isCreated()).andReturn();
        long slotId=mapper.readTree(slotResult.getResponse().getContentAsString()).get("id").asLong();

        long request1=createRequest(slotId,"request one",learnerToken1);
        long request2=createRequest(slotId,"request two",learnerToken2);

        ExecutorService pool=Executors.newFixedThreadPool(2);
        CountDownLatch ready=new CountDownLatch(2);
        CountDownLatch start=new CountDownLatch(1);
        List<Future<Integer>> futures=new ArrayList<>();
        futures.add(pool.submit(() -> decide(request1,tutorToken,ready,start)));
        futures.add(pool.submit(() -> decide(request2,tutorToken,ready,start)));
        ready.await();
        start.countDown();

        int success=0;
        for(Future<Integer> future:futures) if(future.get()==200) success++;
        pool.shutdown();
        assertEquals(1,success,"exactly one concurrent confirmation should succeed");
    }

    private int decide(long requestId,String tutorToken,CountDownLatch ready,CountDownLatch start) throws Exception {
        ready.countDown();
        start.await();
        return mvc.perform(post("/api/final/requests/"+requestId+"/decision")
                .header("Authorization","Bearer "+tutorToken)
                .contentType(MediaType.APPLICATION_JSON).content("{\"accept\":true}"))
                .andReturn().getResponse().getStatus();
    }

    private long createRequest(long slotId,String topic,String learnerToken) throws Exception {
        MvcResult result=mvc.perform(post("/api/final/requests").header("Authorization","Bearer "+learnerToken)
                .contentType(MediaType.APPLICATION_JSON).content("{\"slotId\":"+slotId+",\"topic\":\""+topic+"\"}"))
                .andExpect(status().isCreated()).andReturn();
        JsonNode body=mapper.readTree(result.getResponse().getContentAsString());
        return body.get("id").asLong();
    }

    private String register(String localPart,String role) throws Exception {
        MvcResult result=mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\""+localPart+"@example.test\",\"password\":\"password\",\"role\":\""+role+"\"}"))
                .andExpect(status().isCreated()).andReturn();
        return mapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }
}
