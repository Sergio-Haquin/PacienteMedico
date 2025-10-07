import jakarta.persistence.*;
import jpa.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("persistenceUnit");
        EntityManager em = emf.createEntityManager();

        try {

            // Creacion y Persistencia de entidades
            em.getTransaction().begin();

            Medicamento m1 = new Medicamento("Paracetamol", "Acetaminofeno",500);
            Medicamento m2 = new Medicamento("Ibuprofeno","Acido 2-(4-isobutilfenil) propanoico",600);
            Medicamento m3 = new Medicamento("Aspirina","Acido acetilsalicilico",100);
            Medicamento m4 = new Medicamento("Amoxicilina","Amoxicilina trihidrato",50);

            em.persist(m1);
            em.persist(m2);
            em.persist(m3);
            em.persist(m4);

            Consulta c1 = new Consulta(LocalDate.of(2025,1,10),"Cefalea transional. Se recomienda Paracetamol.");
            Consulta c2 = new Consulta(LocalDate.of(2025, 1, 15),"Control anual. Se ajusta medicación de asma.");
            Consulta c3 = new Consulta(LocalDate.of(2025, 1, 20),"Síndrome gripal leve.");
            Consulta c4 = new Consulta(LocalDate.of(2025, 1, 25),"Dolor abdominal. Sospecha de gastroenteritis.");

            em.persist(c1);
            em.persist(c2);
            em.persist(c3);
            em.persist(c4);

            Paciente p1 = new Paciente("Juan","Rodríguez",45,"20123456","OSDE",LocalDate.of(1980,5,10),'M',new ArrayList<>(),new ArrayList<>(Arrays.asList(m1,m2)));
            Paciente p2 = new Paciente("María","Giménez",25,"35987654","PAMI",LocalDate.of(2000,2,9),'F',new ArrayList<>(),new ArrayList<>(Arrays.asList(m4)));
            Paciente p3 = new Paciente("Pedro","Acosta",32,"28555999","OSDE",LocalDate.of(1993,11,5),'M',new ArrayList<>(),new ArrayList<>(Arrays.asList(m3)));
            p1.getConsultas().addAll(Arrays.asList(c1, c4));
            p2.getConsultas().add(c2);
            p3.getConsultas().add(c3);

            em.persist(p1);
            em.persist(p2);
            em.persist(p3);

            HistoriaClinica hc1 = new HistoriaClinica("Historial inicial. Sin antecedentes crónicos, alergia a la penicilina.",p1);
            HistoriaClinica hc2 = new HistoriaClinica("Historial de control. Asma leve, requiere inhalador preventivo.",p2);
            HistoriaClinica hc3 = new HistoriaClinica("Historial creado en el primer control. Sin alergias, antecedentes de fractura de clavícula a los 10 años.",p3);

            em.persist(hc1);
            em.persist(hc2);
            em.persist(hc3);

            Medico med1 = new Medico("Juan","Gómez",55,"Cardiología","MG5543",new ArrayList<>());
            Medico med2 = new Medico("Ana","Pérez",38,"Pediatría","AP3811",new ArrayList<>());
            med1.getConsultas().addAll(Arrays.asList(c1, c3));
            med2.getConsultas().addAll(Arrays.asList(c2, c4));

            em.persist(med1);
            em.persist(med2);

            em.getTransaction().commit();

            // Consultas

            //  Listar todos los pacientes mayores de 30 años.
            System.out.println("Pacientes mayores a 30 años: ");
            List<Paciente> pacientesMas30 = em.createQuery("SELECT p FROM Paciente p WHERE p.edad > 30", Paciente.class).getResultList();
            pacientesMas30.forEach(System.out::println);

            //	Obtener todas las consultas realizadas por un médico específico.
            System.out.println("Consultas del medico Juan Gomez: ");
            List<Consulta> consultasMedico = em.createQuery("SELECT c FROM Medico m JOIN m.consultas c WHERE m.nombre = :nombre", Consulta.class).setParameter("nombre","Juan").getResultList();
            consultasMedico.forEach(System.out::println);

            //	Mostrar todos los medicamentos asociados a un paciente.
            System.out.println("Medicamentos asociados a un Paciente: ");
            List<Medicamento> medicamentosPaciente = em.createQuery("SELECT p.nombre, m FROM Paciente p JOIN p.medicamentos m WHERE p.nombre = :nombre", Medicamento.class).setParameter("nombre","Juan").getResultList();
            medicamentosPaciente.forEach(System.out::println);

            //	Listar las consultas con su diagnóstico y el nombre del paciente.
            System.out.println("Consultas con Diagnostico y Paciente: ");
            List<Object[]> diagnosticoPaciente = em.createQuery("SELECT c.diagnostico, p.nombre FROM Paciente p JOIN p.consultas c",Object[].class).getResultList();
            for (Object[] fila : diagnosticoPaciente) {
                System.out.println("Diagnóstico: " + fila[0] + " | Paciente: " + fila[1]);
            }

            //	Calcular el promedio de edad de los pacientes.
            System.out.println("Promedio de edad de Pacientes: ");
            Double promedioEdad = em.createQuery("SELECT AVG(p.edad) FROM Paciente p",Double.class).getSingleResult();
            System.out.println(promedioEdad);

            // 	Listar todos los pacientes que tienen una obra social específica.
            System.out.println("Pacientes con misma obra social: ");
            List<Paciente> mismaObraSocial = em.createQuery("SELECT p FROM Paciente p WHERE p.obraSocial = :obraSocial",Paciente.class).setParameter("obraSocial","OSDE").getResultList();
            mismaObraSocial.forEach(System.out::println);

            //	Mostrar los médicos y la cantidad de consultas que atendieron.
            System.out.println("Cantidad de consultas de Medicos: ");
            List<Object[]> cantidadConsultasPorMedico = em.createQuery("SELECT m.nombre, COUNT(c) FROM Medico m JOIN m.consultas c GROUP BY m.nombre",Object[].class).getResultList();
            for (Object[] fila : cantidadConsultasPorMedico) {
                System.out.println(fila[0] + " atendió " + fila[1] + " consultas");
            }

            //	Obtener todos los pacientes junto con la descripción de su historia clínica.
            System.out.println("Pacientes y su historia clinica: ");
            List<Object[]> pacientesHistoriaClinica = em.createQuery("SELECT p.nombre, hc.descripcion FROM HistoriaClinica hc JOIN hc.paciente p",Object[].class).getResultList();
            for (Object[] fila : pacientesHistoriaClinica) {
                System.out.println("Paciente: " + fila[0] + " | Historia: " + fila[1]);
            }

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
        } finally {
            em.close();
            emf.close();
        }
    }
}
