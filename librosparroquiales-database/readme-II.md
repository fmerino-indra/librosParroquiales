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