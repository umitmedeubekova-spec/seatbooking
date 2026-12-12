package com.example.demo.integration.university;

import com.example.demo.student.Student;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class UniversityStudentAdapterTest {

    @Test
    void ignoresNewFieldsFromExternalSystem() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://university.test");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://university.test/students/42"))
                .andRespond(withSuccess("""
                        {"fullName": "Айгерім Сәрсен", "group": "ИС-21", "newField": "x"}
                        """, MediaType.APPLICATION_JSON));

        UniversityStudentAdapter adapter = new UniversityStudentAdapter(builder.build());

        Student student = adapter.findById("42").orElseThrow();
        assertThat(student.firstName()).isEqualTo("Айгерім");
        assertThat(student.lastName()).isEqualTo("Сәрсен");
        assertThat(student.group()).isEqualTo("ИС-21");
        server.verify();
    }
}
