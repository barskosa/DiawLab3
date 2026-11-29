package br.com.matriz.seed;

import br.com.matriz.dto.CurriculoDtos.CurriculoRequest;
import br.com.matriz.dto.CurriculoDtos.OfertaRequest;
import br.com.matriz.dto.MatriculaDtos.MatriculaRequest;
import br.com.matriz.model.*;
import br.com.matriz.repository.*;
import br.com.matriz.service.CurriculoService;
import br.com.matriz.service.MatriculaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.*;

/**
 * Popula um banco vazio com um cenário de demonstração que exercita todas as regras:
 * uma disciplina lotada (60/60), uma abaixo do mínimo, um aluno com a grade completa
 * (4 + 2) e um semestre anterior já encerrado, com disciplinas ativas e canceladas.
 */
@Component
@Order(0)
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DadosDemonstracao implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DadosDemonstracao.class);
    private static final String[] NOMES = {"Ana", "Bruno", "Camila", "Diego", "Eduarda", "Felipe", "Gabriela",
            "Henrique", "Isabela", "Júlio", "Larissa", "Mateus", "Natália", "Otávio", "Paula", "Rafael", "Sofia",
            "Thiago", "Vitória", "Yuri"};
    private static final String[] SOBRENOMES = {"Almeida", "Barros", "Costa", "Dias", "Esteves", "Farias", "Gomes",
            "Lopes", "Martins", "Nunes", "Oliveira", "Pereira", "Rocha"};

    private final UsuarioRepository usuarios;
    private final CursoRepository cursos;
    private final DisciplinaRepository disciplinas;
    private final CurriculoRepository curriculoRepository;
    private final CurriculoService curriculos;
    private final MatriculaService matriculas;
    private final PasswordEncoder encoder;
    private final Clock clock;

    public DadosDemonstracao(UsuarioRepository usuarios, CursoRepository cursos, DisciplinaRepository disciplinas,
                             CurriculoRepository curriculoRepository, CurriculoService curriculos,
                             MatriculaService matriculas, PasswordEncoder encoder, Clock clock) {
        this.usuarios = usuarios;
        this.cursos = cursos;
        this.disciplinas = disciplinas;
        this.curriculoRepository = curriculoRepository;
        this.curriculos = curriculos;
        this.matriculas = matriculas;
        this.encoder = encoder;
        this.clock = clock;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (usuarios.count() > 0) {
            return;
        }
        log.info("Banco vazio: criando dados de demonstração...");
        LocalDate hoje = LocalDate.now(clock);

        Curso es = cursos.save(new Curso("Engenharia de Software", 240));
        Curso cc = cursos.save(new Curso("Ciência da Computação", 260));
        Curso si = cursos.save(new Curso("Sistemas de Informação", 220));
        Map<String, Disciplina> d = new LinkedHashMap<>();
        disciplina(d, "ES101", "Algoritmos e Estruturas de Dados", 4, "680.00", es);
        disciplina(d, "ES102", "Desenvolvimento de Interfaces Web", 4, "640.00", es);
        disciplina(d, "ES103", "Modelagem de Software", 4, "620.00", es);
        disciplina(d, "ES104", "Banco de Dados", 4, "650.00", es);
        disciplina(d, "ES105", "Engenharia de Requisitos", 2, "380.00", es);
        disciplina(d, "ES106", "Arquitetura de Software", 4, "700.00", es);
        disciplina(d, "ES107", "Testes de Software", 2, "400.00", es);
        disciplina(d, "CC201", "Cálculo I", 4, "600.00", cc);
        disciplina(d, "CC202", "Sistemas Operacionais", 4, "660.00", cc);
        disciplina(d, "CC203", "Inteligência Artificial", 4, "720.00", cc);
        disciplina(d, "SI301", "Gestão de Projetos", 2, "360.00", si);
        disciplina(d, "SI302", "Empreendedorismo Digital", 2, "340.00", si);

        Secretaria secretaria = new Secretaria("Helena Duarte", "secretaria", "secretaria@matriz.edu", "Secretaria Acadêmica");
        usuario(secretaria, "secretaria123");
        Professor ana = (Professor) usuario(new Professor("Ana Ribeiro", "professor", "ana.ribeiro@matriz.edu", "Computação"), "professor123");
        Professor carlos = (Professor) usuario(new Professor("Carlos Menezes", "carlos", "carlos.menezes@matriz.edu", "Matemática"), "professor123");
        Professor beatriz = (Professor) usuario(new Professor("Beatriz Lima", "beatriz", "beatriz.lima@matriz.edu", "Gestão"), "professor123");

        Aluno joao = (Aluno) usuario(new Aluno("João Pedro Santos", "aluno", "joao.santos@matriz.edu", "2026001", es.getId()), "aluno123");
        Aluno maria = (Aluno) usuario(new Aluno("Maria Clara Souza", "maria", "maria.souza@matriz.edu", "2026002", es.getId()), "aluno123");
        Aluno lucas = (Aluno) usuario(new Aluno("Lucas Ferreira", "lucas", "lucas.ferreira@matriz.edu", "2026003", cc.getId()), "aluno123");

        String hashTurma = encoder.encode("aluno123");
        List<Aluno> turma = new ArrayList<>();
        for (int i = 0; i < 60; i++) {
            String nome = NOMES[i % NOMES.length] + " " + SOBRENOMES[(i * 7) % SOBRENOMES.length];
            Aluno a = new Aluno(nome, String.format("aluno%02d", i + 1), null, String.format("2026%03d", 100 + i),
                    (i % 4 == 0 ? cc : es).getId());
            a.setSenhaHash(hashTurma);
            turma.add(usuarios.save(a));
        }

        // Semestre anterior, já encerrado: ES105 e SI301 ativas, CC202 cancelada (2 alunos).
        Curriculo anterior = semestre(semestreAnterior(hoje), hoje.minusDays(1), hoje.plusDays(1));
        String es105 = ofertar(anterior, d.get("ES105"), ana);
        String cc202a = ofertar(anterior, d.get("CC202"), carlos);
        String si301a = ofertar(anterior, d.get("SI301"), beatriz);
        curriculos.abrirMatriculas(anterior.getId());
        for (Aluno a : List.of(joao, maria, lucas, turma.get(0), turma.get(1), turma.get(2))) matricular(a, es105, TipoMatricula.OBRIGATORIA);
        for (Aluno a : List.of(joao, lucas)) matricular(a, cc202a, TipoMatricula.OBRIGATORIA);
        for (Aluno a : List.of(maria, turma.get(3), turma.get(4), turma.get(5))) matricular(a, si301a, TipoMatricula.OPTATIVA);
        curriculos.encerrarMatriculas(anterior.getId());
        Curriculo encerrado = curriculos.buscar(anterior.getId());
        encerrado.setPeriodo(new PeriodoMatricula(hoje.minusMonths(6), hoje.minusMonths(6).plusDays(20)));
        curriculoRepository.save(encerrado);

        // Semestre atual, com matrículas abertas.
        Curriculo atual = semestre(semestreAtual(hoje), hoje.minusDays(5), hoje.plusDays(25));
        Map<String, String> o = new HashMap<>();
        for (var e : Map.of("ES101", ana, "ES102", ana, "ES103", carlos, "ES104", carlos, "ES106", ana,
                "ES107", beatriz, "CC201", carlos, "CC203", ana, "SI301", beatriz, "SI302", beatriz).entrySet()) {
            o.put(e.getKey(), ofertar(atual, d.get(e.getKey()), e.getValue()));
        }
        curriculos.abrirMatriculas(atual.getId());

        for (int i = 0; i < turma.size(); i++) {
            Aluno a = turma.get(i);
            List<String> escolhas = new ArrayList<>(List.of("ES102"));          // 60/60: lotada
            if (i < 34) escolhas.add("ES101");
            if (i % 3 == 0) escolhas.add("ES104");
            if (i < 8) escolhas.add("ES103");
            if (i >= 40 && i < 52) escolhas.add("CC201");
            if (i % 5 == 1) escolhas.add("CC203");
            if (i % 6 == 2) escolhas.add("SI301");
            int obrigatorias = 0, optativas = 0;
            for (String codigo : escolhas) {
                if (obrigatorias < Aluno.MAX_OBRIGATORIAS) {
                    matricular(a, o.get(codigo), TipoMatricula.OBRIGATORIA);
                    obrigatorias++;
                } else if (optativas < Aluno.MAX_OPTATIVAS) {
                    matricular(a, o.get(codigo), TipoMatricula.OPTATIVA);
                    optativas++;
                }
            }
        }
        // Maria: grade completa (4 obrigatórias + 2 optativas). ES107 fica com 2 alunos (abaixo do mínimo).
        for (String c : List.of("ES101", "ES103", "ES104", "ES106")) matricular(maria, o.get(c), TipoMatricula.OBRIGATORIA);
        for (String c : List.of("ES107", "SI301")) matricular(maria, o.get(c), TipoMatricula.OPTATIVA);
        // João: 2 obrigatórias, deixando vagas na grade para a demonstração.
        for (String c : List.of("ES101", "ES104")) matricular(joao, o.get(c), TipoMatricula.OBRIGATORIA);
        // Lucas
        for (String c : List.of("CC201", "CC203")) matricular(lucas, o.get(c), TipoMatricula.OBRIGATORIA);
        matricular(lucas, o.get("ES107"), TipoMatricula.OPTATIVA);

        // Próximo semestre ainda em preparação.
        Curriculo proximo = semestre(semestreSeguinte(semestreAtual(hoje)), hoje.plusMonths(5), hoje.plusMonths(5).plusDays(20));
        ofertar(proximo, d.get("ES106"), ana);
        ofertar(proximo, d.get("CC202"), carlos);

        log.info("Dados de demonstração criados: logins secretaria/secretaria123, professor/professor123, aluno/aluno123.");
    }

    private void disciplina(Map<String, Disciplina> mapa, String codigo, String nome, int creditos, String valor, Curso curso) {
        mapa.put(codigo, disciplinas.save(new Disciplina(codigo, nome, creditos, new BigDecimal(valor), curso.getId())));
    }

    private Usuario usuario(Usuario u, String senha) {
        u.definirSenha(senha, encoder);
        return usuarios.save(u);
    }

    private Curriculo semestre(String semestre, LocalDate inicio, LocalDate fim) {
        return curriculos.buscar(curriculos.criar(new CurriculoRequest(semestre, inicio, fim)).id());
    }

    private String ofertar(Curriculo c, Disciplina d, Professor p) {
        return curriculos.adicionarOferta(c.getId(), new OfertaRequest(d.getId(), p.getId())).id();
    }

    private void matricular(Aluno a, String ofertaId, TipoMatricula tipo) {
        matriculas.matricular(a.getId(), new MatriculaRequest(ofertaId, tipo));
    }

    static String semestreAtual(LocalDate hoje) {
        // O currículo aberto é sempre o do semestre seguinte ao corrente ("vai ocorrer no semestre seguinte").
        return semestreSeguinte(hoje.getYear() + "/" + (hoje.getMonthValue() <= 6 ? 1 : 2));
    }

    static String semestreAnterior(LocalDate hoje) {
        return hoje.getYear() + "/" + (hoje.getMonthValue() <= 6 ? 1 : 2);
    }

    static String semestreSeguinte(String semestre) {
        int ano = Integer.parseInt(semestre.substring(0, 4));
        return semestre.endsWith("/1") ? ano + "/2" : (ano + 1) + "/1";
    }
}
