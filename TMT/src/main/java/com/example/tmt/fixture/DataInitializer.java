package com.example.tmt.fixture;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
 
import com.example.tmt.model.Client;
import com.example.tmt.model.Convention;
import com.example.tmt.model.Formateur;
import com.example.tmt.model.Formation;
import com.example.tmt.model.Participant;
import com.example.tmt.model.Role;
import com.example.tmt.model.Seance;
import com.example.tmt.model.User;
import com.example.tmt.repository.ClientRepository;
import com.example.tmt.repository.ConventionRepository;
import com.example.tmt.repository.FormateurRepository;
import com.example.tmt.repository.FormationRepository;
import com.example.tmt.repository.ParticipantRepository;
import com.example.tmt.repository.SeanceRepository;
import com.example.tmt.repository.UserRepository;
 
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
 
/**
 * Jeu de données de développement (équivalent de AppFixtures.php).
 * Ne s'exécute qu'avec le profil "dev", et seulement si la base est vide.
 */
@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
	private final UserRepository userRepository;
	private final FormateurRepository formateurRepository;
	private final FormationRepository formationRepository;
	private final ClientRepository clientRepository;
	private final ConventionRepository conventionRepository;
	private final SeanceRepository seanceRepository;
	private final ParticipantRepository participantRepository;
	private final PasswordEncoder passwordEncoder;

	// A08 - Data Integrity : mots de passe externalisés dans application-dev.properties
	// Surchargeable via FIXTURE_*_PASSWORD pour éviter les credentials hardcodés en source
	@Value("${fixture.user.password}")
	private String userPassword;

	@Value("${fixture.admin.password}")
	private String adminPassword;

	@Value("${fixture.superadmin.password}")
	private String superAdminPassword;
 
	@Transactional
	@Override
	public void run(String... args) {
		if (userRepository.count() > 0) {
			log.info("Données déjà présentes, initialisation ignorée");
			return;
		}

		// A08 - Data Integrity : avertissement visible dans les logs au démarrage
		log.warn("================================================================");
		log.warn("PROFIL DEV — Création d'un jeu de données de développement.");
		log.warn("NE PAS UTILISER EN PRODUCTION.");
		log.warn("Credentials : user@tmt.fr / admin@tmt.fr / superadmin@tmt.fr");
		log.warn("Remplacer les mots de passe via FIXTURE_*_PASSWORD en production.");
		log.warn("================================================================");

		createUsers();
 
		Formateur formateur = createFormateur();
		Formation formation = createFormation(formateur);
		Client client = createClient();
		Convention convention = createConvention(client, formation);
		createSeance(convention);
		createParticipant(convention);
 
		log.info("Jeu de données de développement créé");
	}
 
	private void createUsers() {
		userRepository.save(buildUser("user@tmt.fr", userPassword, Role.USER));
		userRepository.save(buildUser("admin@tmt.fr", adminPassword, Role.ADMIN));
		userRepository.save(buildUser("superadmin@tmt.fr", superAdminPassword, Role.SUPER_ADMIN));
	}
 
	private User buildUser(String email, String rawPassword, Role role) {
		User user = new User();
		user.setEmail(email);
		user.setPassword(passwordEncoder.encode(rawPassword));
		user.setRole(role);
		return user;
	}
 
	private Formateur createFormateur() {
		Formateur formateur = new Formateur();
		formateur.setFirstname("Jean");
		formateur.setLastname("Dupont");
		formateur.setEmail("jean.dupont@formateur.fr");
		formateur.setPhone("0601020304");
		formateur.setType("Indépendant");
		formateur.setSirenSiret("12345678900012");
		return formateurRepository.save(formateur);
	}
 
	private Formation createFormation(Formateur formateur) {
		Formation formation = new Formation();
		formation.setName("Initiation à Java");
		formation.setGlobalObjective("Acquérir les bases de la programmation en Java");
		formation.setEducationalObjective("Comprendre la syntaxe, la POO et les collections");
		formation.setProgram("Jour 1 : syntaxe. Jour 2 : POO. Jour 3 : collections et exceptions.");
		formation.setDuration(21);
		formation.setPrerequisites("Connaître les bases de l'algorithmique");
		formation.setParticipants(10);
		formation.setTrainer(formateur);
		formation.setStatus(true);
		formation.setPublicVise("Développeurs débutants");
		formation.setRythm("3 jours consécutifs");
		formation.setPlace("Paris");
		formation.setPrice(1500);
		formation.setHoraires("9h-12h30 / 13h30-17h");
		formation.setMinParticipants(3);
		formation.setContact("contact@tmt.fr");
		return formationRepository.save(formation);
	}
 
	private Client createClient() {
		Client client = new Client();
		client.setName("Acme SAS");
		client.setType("Entreprise");
		client.setSirenSiret("98765432100015");
		client.setRepresentative("Marie Martin");
		client.setJob("Responsable RH");
		client.setEmail("marie.martin@acme.fr");
		client.setPhone("0102030405");
		client.setAddress("10 rue de la Paix");
		client.setPostalCode("75002");
		client.setCity("Paris");
		return clientRepository.save(client);
	}
 
	private Convention createConvention(Client client, Formation formation) {
		Convention convention = new Convention();
		convention.setClient(client);
		convention.setFormation(formation);
		convention.setRythm("3 jours consécutifs");
		convention.setNbParticipants(1);
		convention.setNbSeances(1);
		return conventionRepository.save(convention);
	}
 
	private void createSeance(Convention convention) {
		Seance seance = new Seance();
		seance.setDate(LocalDate.now().plusWeeks(2));
		seance.setConvention(convention);
		seanceRepository.save(seance);
	}
 
	private void createParticipant(Convention convention) {
		Participant participant = new Participant();
		participant.setName("Paul Durand");
		participant.setEmail("paul.durand@acme.fr");
		participant.setJob("Développeur");
		// Participant est le côté propriétaire du ManyToMany :
		// c'est cet ajout qui remplit la table participant_convention.
		participant.getConventions().add(convention);
		participantRepository.save(participant);
	}
}
