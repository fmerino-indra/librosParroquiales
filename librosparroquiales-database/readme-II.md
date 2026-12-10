git show :2:.gitignore
git show :3:.gitignore
git diff :2:.gitignore :3:.gitignore
------------------
git checkout --theirs -- .gitignore
git add -- .gitignore
--------------------------

git log --graph --decorate --oneline --all

git log --graph --decorate --oneline --all -20
git log --graph --decorate --oneline main origin/main tests/unit-services

gitk --all

git log --graph --decorate --oneline --all --date=short --pretty='%h %ad %d %s'



Pull Request
------------

gh pr create \
  --base main \
  --head tests/unit-services \
  --title "Añadir pruebas unitarias de los servicios" \
  --body "Añade tests unitarios con Mockito para BaptismRequestServiceImpl, PersonServiceImpl y RelativeServiceImpl."
  

gh pr create \
  --repo fmerino-indra/librosParroquiales \
  --base main \
  --head tests/classify-unit-integration \
  --title "Separate unit, integration, and legacy integration test suites" \
  --body $'## Summary\n\n- Require `Relative.personData` to be present when a relative is persisted.\n- Add service validation that rejects father, mother, and grandparents without person data before repository calls.\n- Fix JPA inheritance imports in `Relative`.\n- Add isolated H2 integration coverage for relative/person cardinality, baptism request persistence, repository queries, and parish/priest persistence.\n- Preserve existing integration tests as legacy tests instead of removing them.\n\n## Test classification\n\n- `unit`: unit tests.\n- `integration`: new isolated integration tests.\n- `old-integration`: existing legacy integration tests.\n\n## Maven profiles\n\n- `unit-tests`: runs the `unit` tag; active by default.\n- `integration-tests`: runs the `integration` tag.\n- `old-integration-tests`: runs the `old-integration` tag.\n\n## Execution\n\n```bash\nmvn -pl librosparroquiales-model test\nmvn -pl librosparroquiales-model -Pintegration-tests test\nmvn -pl librosparroquiales-model -Pold-integration-tests test\n```\n\n## Integration coverage\n\n- Relative persistence with mandatory person data.\n- Person persistence without an associated relative.\n- Optional baptism request relatives.\n- Baptism request persistence with a father and person data.\n- Candidate search by full name, date boundaries, empty results, pagination, and appointment ordering.\n- Parish/address persistence.\n- Active parish priest persistence.\n\n## Existing tests\n\nExisting integration tests are retained under `old-integration` and separated from the new H2-based suite. The new integration tests use synthetic fixtures and automatic transaction rollback.'


gh pr create \
  --repo fmerino-indra/librosParroquiales \
  --base main \
  --head tests/javafx-web-suite \
  --title "Separate unit, integration, and legacy integration test suites" \
  --body $'## Summary\n\n- Require `Relative.personData` to be present when a relative is persisted.\n- Add service validation that rejects father, mother, and grandparents without person data before repository calls.\n- Fix JPA inheritance imports in `Relative`.\n- Add isolated H2 integration coverage for relative/person cardinality, baptism request persistence, repository queries, and parish/priest persistence.\n- Preserve existing integration tests as legacy tests instead of removing them.\n\n## Test classification\n\n- `unit`: unit tests.\n- `integration`: new isolated integration tests.\n- `old-integration`: existing legacy integration tests.\n\n## Maven profiles\n\n- `unit-tests`: runs the `unit` tag; active by default.\n- `integration-tests`: runs the `integration` tag.\n- `old-integration-tests`: runs the `old-integration` tag.\n\n## Execution\n\n```bash\nmvn -pl librosparroquiales-model test\nmvn -pl librosparroquiales-model -Pintegration-tests test\nmvn -pl librosparroquiales-model -Pold-integration-tests test\n```\n\n## Integration coverage\n\n- Relative persistence with mandatory person data.\n- Person persistence without an associated relative.\n- Optional baptism request relatives.\n- Baptism request persistence with a father and person data.\n- Candidate search by full name, date boundaries, empty results, pagination, and appointment ordering.\n- Parish/address persistence.\n- Active parish priest persistence.\n\n## Existing tests\n\nExisting integration tests are retained under `old-integration` and separated from the new H2-based suite. The new integration tests use synthetic fixtures and automatic transaction rollback.'

Tests
-----

Clase común:

@Configuration
@EntityScan(basePackages = {"org.fmm.librosparroquiales.common.model","org.fmm.oauth2.common.model.model"})
@EnableJpaRepositories(basePackages = {"org.fmm.librosparroquiales.common.repository","org.fmm.oauth2.common.model.repository"})
@PropertySource(value="classpath:lib-test-application.yaml", factory = YamlPropertySourceFactory.class)
public class LibrosParroquialesCommonEntityTestConfiguration {
    @PostConstruct
    public void init() {
        System.out.println("TestPropertiesConfig ha sido cargado por Spring");
    }
}

Clase que usa la común:

@Rollback(false)
@DataJpaTest
// No reemplaces la base de datos real por una embebida.
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
//@Import(CommunityMgmtCommonTestConfiguration.class)
@ContextConfiguration(classes = LibrosParroquialesCommonEntityTestConfiguration.class)
class LibrosParroquialesBaptismInsertionsTests {

    @Autowired
    private BaptismalCandidateRepository baptismalCandidateRepository;
    
    @Test
    private ...
...
}  