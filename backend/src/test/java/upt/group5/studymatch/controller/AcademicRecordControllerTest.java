package upt.group5.studymatch.controller;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import upt.group5.studymatch.dto.AcademicRecordResponseDTO;
import upt.group5.studymatch.dto.AcademicRecordRequestDTO;
import upt.group5.studymatch.model.AcademicRecord;
import upt.group5.studymatch.model.CourseUnit;
import upt.group5.studymatch.model.Student;
import upt.group5.studymatch.service.AcademicRecordService;

class AcademicRecordControllerTest {

    @Test
    void shouldIncludeCourseUnitNameInAcademicRecordResponses() {

        AcademicRecordService service =
                mock(AcademicRecordService.class);

        AcademicRecordController controller =
                new AcademicRecordController(service);

        Student student = new Student(
                "999701",
                "Test Student",
                "test@example.com"
        );

        student.setId(1L);

        CourseUnit unit = new CourseUnit(
                "Programming 1", null
        );

        unit.setId(2L);

        AcademicRecord record = new AcademicRecord(
                student, unit, "Test 1", 17
        );

        record.setId(3L);

        when(service.getAcademicRecordsByStudent(1L))
                .thenReturn(List.of(record));

        List<AcademicRecordResponseDTO> result =
                controller.getAcademicRecords(1L);

        assertEquals(1, result.size());
        assertEquals(2L, result.get(0).getCourseUnitId());
        assertEquals(
                "Programming 1",
                result.get(0).getCourseUnitName()
        );

        AcademicRecordRequestDTO request =
                new AcademicRecordRequestDTO();

        request.setCourseUnitId(2L);
        request.setAssessmentName("Test 1");
        request.setGrade(17);

        when(service.addAcademicRecord(1L, 2L, "Test 1", 17))
                .thenReturn(record);

        AcademicRecordResponseDTO created =
                controller.addAcademicRecord(1L, request)
                        .getBody();

        assertEquals(
                "Programming 1",
                created.getCourseUnitName()
        );
    }
}