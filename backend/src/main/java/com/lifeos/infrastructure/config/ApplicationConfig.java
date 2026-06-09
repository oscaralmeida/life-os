package com.lifeos.infrastructure.config;



import com.lifeos.application.TaskEnricher;

import com.lifeos.application.ports.GoalRepository;

import com.lifeos.application.ports.SubtaskRepository;

import com.lifeos.application.ports.TagRepository;

import com.lifeos.application.ports.TaskRepository;

import com.lifeos.application.usecases.CompleteTaskUseCase;

import com.lifeos.application.usecases.CreateGoalUseCase;

import com.lifeos.application.usecases.CreateSubtaskUseCase;

import com.lifeos.application.usecases.CreateTagUseCase;

import com.lifeos.application.usecases.CreateTaskUseCase;

import com.lifeos.application.usecases.DeleteGoalUseCase;

import com.lifeos.application.usecases.DeleteSubtaskUseCase;

import com.lifeos.application.usecases.GetGoalUseCase;

import com.lifeos.application.usecases.GetTaskUseCase;

import com.lifeos.application.usecases.LinkTaskToGoalUseCase;

import com.lifeos.application.usecases.ListCompletedTasksUseCase;

import com.lifeos.application.usecases.ListGoalTasksUseCase;

import com.lifeos.application.usecases.ListGoalsUseCase;

import com.lifeos.application.usecases.ListPendingTasksUseCase;

import com.lifeos.application.usecases.ListSubtasksUseCase;

import com.lifeos.application.usecases.ListTagsUseCase;

import com.lifeos.application.usecases.SetTaskTagsUseCase;

import com.lifeos.application.usecases.UncompleteTaskUseCase;

import com.lifeos.application.usecases.UnlinkTaskFromGoalUseCase;

import com.lifeos.application.usecases.UpdateGoalUseCase;

import com.lifeos.application.usecases.UpdateSubtaskUseCase;

import com.lifeos.application.usecases.UpdateTaskUseCase;

import com.lifeos.infrastructure.persistence.GoalJpaRepository;

import com.lifeos.infrastructure.persistence.JpaGoalRepository;

import com.lifeos.infrastructure.persistence.JpaSubtaskRepository;

import com.lifeos.infrastructure.persistence.JpaTagRepository;

import com.lifeos.infrastructure.persistence.JpaTaskRepository;

import com.lifeos.infrastructure.persistence.SubtaskJpaRepository;

import com.lifeos.infrastructure.persistence.TagJpaRepository;

import com.lifeos.infrastructure.persistence.TaskJpaRepository;

import com.lifeos.infrastructure.persistence.TaskTagJpaRepository;

import org.springframework.context.annotation.Bean;

import org.springframework.context.annotation.Configuration;



@Configuration

public class ApplicationConfig {



    @Bean

    JpaTaskRepository jpaTaskRepository(TaskJpaRepository taskJpaRepository) {

        return new JpaTaskRepository(taskJpaRepository);

    }



    @Bean

    JpaGoalRepository jpaGoalRepository(GoalJpaRepository goalJpaRepository) {

        return new JpaGoalRepository(goalJpaRepository);

    }



    @Bean

    JpaTagRepository jpaTagRepository(TagJpaRepository tagJpaRepository, TaskTagJpaRepository taskTagJpaRepository) {

        return new JpaTagRepository(tagJpaRepository, taskTagJpaRepository);

    }



    @Bean

    JpaSubtaskRepository jpaSubtaskRepository(SubtaskJpaRepository subtaskJpaRepository) {

        return new JpaSubtaskRepository(subtaskJpaRepository);

    }



    @Bean

    TaskRepository taskRepository(JpaTaskRepository jpaTaskRepository) {

        return jpaTaskRepository;

    }



    @Bean

    GoalRepository goalRepository(JpaGoalRepository jpaGoalRepository) {

        return jpaGoalRepository;

    }



    @Bean

    TagRepository tagRepository(JpaTagRepository jpaTagRepository) {

        return jpaTagRepository;

    }



    @Bean

    SubtaskRepository subtaskRepository(JpaSubtaskRepository jpaSubtaskRepository) {

        return jpaSubtaskRepository;

    }



    @Bean

    TaskEnricher taskEnricher(TagRepository tagRepository, SubtaskRepository subtaskRepository) {

        return new TaskEnricher(tagRepository, subtaskRepository);

    }



    @Bean

    CreateTaskUseCase createTaskUseCase(

            TaskRepository taskRepository, GoalRepository goalRepository, TaskEnricher taskEnricher) {

        return new CreateTaskUseCase(taskRepository, goalRepository, taskEnricher);

    }



    @Bean

    ListPendingTasksUseCase listPendingTasksUseCase(

            TaskRepository taskRepository, TagRepository tagRepository, TaskEnricher taskEnricher) {

        return new ListPendingTasksUseCase(taskRepository, tagRepository, taskEnricher);

    }



    @Bean

    ListCompletedTasksUseCase listCompletedTasksUseCase(

            TaskRepository taskRepository, TaskEnricher taskEnricher) {

        return new ListCompletedTasksUseCase(taskRepository, taskEnricher);

    }



    @Bean

    CompleteTaskUseCase completeTaskUseCase(TaskRepository taskRepository, TaskEnricher taskEnricher) {

        return new CompleteTaskUseCase(taskRepository, taskEnricher);

    }



    @Bean

    UpdateTaskUseCase updateTaskUseCase(TaskRepository taskRepository, TaskEnricher taskEnricher) {

        return new UpdateTaskUseCase(taskRepository, taskEnricher);

    }



    @Bean

    GetTaskUseCase getTaskUseCase(TaskRepository taskRepository, TaskEnricher taskEnricher) {

        return new GetTaskUseCase(taskRepository, taskEnricher);

    }



    @Bean

    UncompleteTaskUseCase uncompleteTaskUseCase(TaskRepository taskRepository, TaskEnricher taskEnricher) {

        return new UncompleteTaskUseCase(taskRepository, taskEnricher);

    }



    @Bean

    CreateGoalUseCase createGoalUseCase(GoalRepository goalRepository) {

        return new CreateGoalUseCase(goalRepository);

    }



    @Bean

    ListGoalsUseCase listGoalsUseCase(GoalRepository goalRepository, TaskRepository taskRepository) {

        return new ListGoalsUseCase(goalRepository, taskRepository);

    }



    @Bean

    GetGoalUseCase getGoalUseCase(

            GoalRepository goalRepository, TaskRepository taskRepository, TaskEnricher taskEnricher) {

        return new GetGoalUseCase(goalRepository, taskRepository, taskEnricher);

    }



    @Bean

    UpdateGoalUseCase updateGoalUseCase(GoalRepository goalRepository, TaskRepository taskRepository) {

        return new UpdateGoalUseCase(goalRepository, taskRepository);

    }



    @Bean

    DeleteGoalUseCase deleteGoalUseCase(GoalRepository goalRepository) {

        return new DeleteGoalUseCase(goalRepository);

    }



    @Bean

    LinkTaskToGoalUseCase linkTaskToGoalUseCase(

            TaskRepository taskRepository, GoalRepository goalRepository, TaskEnricher taskEnricher) {

        return new LinkTaskToGoalUseCase(taskRepository, goalRepository, taskEnricher);

    }



    @Bean

    UnlinkTaskFromGoalUseCase unlinkTaskFromGoalUseCase(

            TaskRepository taskRepository, TaskEnricher taskEnricher) {

        return new UnlinkTaskFromGoalUseCase(taskRepository, taskEnricher);

    }



    @Bean

    ListGoalTasksUseCase listGoalTasksUseCase(

            GoalRepository goalRepository, TaskRepository taskRepository, TaskEnricher taskEnricher) {

        return new ListGoalTasksUseCase(goalRepository, taskRepository, taskEnricher);

    }



    @Bean

    CreateTagUseCase createTagUseCase(TagRepository tagRepository) {

        return new CreateTagUseCase(tagRepository);

    }



    @Bean

    ListTagsUseCase listTagsUseCase(TagRepository tagRepository) {

        return new ListTagsUseCase(tagRepository);

    }



    @Bean

    SetTaskTagsUseCase setTaskTagsUseCase(

            TaskRepository taskRepository, TagRepository tagRepository, TaskEnricher taskEnricher) {

        return new SetTaskTagsUseCase(taskRepository, tagRepository, taskEnricher);

    }



    @Bean

    CreateSubtaskUseCase createSubtaskUseCase(

            TaskRepository taskRepository, SubtaskRepository subtaskRepository) {

        return new CreateSubtaskUseCase(taskRepository, subtaskRepository);

    }



    @Bean

    ListSubtasksUseCase listSubtasksUseCase(

            TaskRepository taskRepository, SubtaskRepository subtaskRepository) {

        return new ListSubtasksUseCase(taskRepository, subtaskRepository);

    }



    @Bean

    UpdateSubtaskUseCase updateSubtaskUseCase(SubtaskRepository subtaskRepository) {

        return new UpdateSubtaskUseCase(subtaskRepository);

    }



    @Bean

    DeleteSubtaskUseCase deleteSubtaskUseCase(SubtaskRepository subtaskRepository) {

        return new DeleteSubtaskUseCase(subtaskRepository);

    }

}

