package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillRepository skillRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll()
                .stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
        return ProjectResponseDTO.from(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projectRepository.findProjectsBySkill(skill)
                .stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long id) {
        if (!developerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Developer", "id", id);
        }
        return projectRepository.findProjectsByDeveloperId(id)
                .stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        String title = ServiceValidationHelper.requireNonBlank(request.getProjectTitle(), "projectTitle");
        String description = ServiceValidationHelper.requireNonBlank(request.getDescription(), "description");
        Developer owner = resolveOwner(request.getOwnerId());

        if (projectRepository.existsByOwnerDeveloperIdAndProjectTitleIgnoreCase(owner.getDeveloperId(), title)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer already owns a project with this title");
        }

        Project project = new Project();
        project.setProjectTitle(title);
        project.setDescription(description);
        project.setOwner(owner);
        project.setGithubUrl(request.getGithubUrl());
        project.setTechStack(ServiceValidationHelper.resolveSkills(skillRepository, request.getTechStackIds()));

        Project savedProject = projectRepository.save(project);
        return ProjectResponseDTO.from(savedProject);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO request) {
        Project existing = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));

        String title = ServiceValidationHelper.requireNonBlank(request.getProjectTitle(), "projectTitle");
        String description = ServiceValidationHelper.requireNonBlank(request.getDescription(), "description");
        Developer owner = resolveOwner(request.getOwnerId());

        if (projectRepository.existsByOwnerDeveloperIdAndProjectTitleIgnoreCaseAndProjectIdNot(
                owner.getDeveloperId(), title, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer already owns a project with this title");
        }

        existing.setProjectTitle(title);
        existing.setDescription(description);
        existing.setOwner(owner);
        existing.setGithubUrl(request.getGithubUrl());
        existing.setTechStack(ServiceValidationHelper.resolveSkills(skillRepository, request.getTechStackIds()));

        Project savedProject = projectRepository.save(existing);
        return ProjectResponseDTO.from(savedProject);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request) {
        Project existing = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));

        String targetTitle = request.getProjectTitle() != null
                ? ServiceValidationHelper.requireNonBlank(request.getProjectTitle(), "projectTitle")
                : existing.getProjectTitle();
        Developer targetOwner = request.getOwnerId() != null
                ? resolveOwner(request.getOwnerId())
                : existing.getOwner();

        if (projectRepository.existsByOwnerDeveloperIdAndProjectTitleIgnoreCaseAndProjectIdNot(
                targetOwner.getDeveloperId(), targetTitle, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer already owns a project with this title");
        }

        existing.setProjectTitle(targetTitle);
        existing.setOwner(targetOwner);

        if (request.getDescription() != null) {
            existing.setDescription(ServiceValidationHelper.requireNonBlank(request.getDescription(), "description"));
        }
        if (request.getGithubUrl() != null) {
            existing.setGithubUrl(request.getGithubUrl());
        }
        if (request.getTechStackIds() != null) {
            existing.setTechStack(ServiceValidationHelper.resolveSkills(skillRepository, request.getTechStackIds()));
        }

        Project savedProject = projectRepository.save(existing);
        return ProjectResponseDTO.from(savedProject);
    }

    private Developer resolveOwner(Long ownerId) {
        if (ownerId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId is required");
        }
        return developerRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", ownerId));
    }
}
