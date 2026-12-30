package net.mehdi.demospringbatch.config;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.FlowBuilder;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.flow.Flow;
import org.springframework.batch.core.job.flow.support.SimpleFlow;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;


@Configuration
public class BatchConfigTest {
    @Bean
    public Step step1(JobRepository jobRepository, PlatformTransactionManager transactionManager){
        return new StepBuilder("step1", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    System.out.println("****** STEP1 Start *****");
                    System.out.println("..................");
                    System.out.println("****** STEP1 End *****");
                    return RepeatStatus.FINISHED;
                })
                .transactionManager(transactionManager)
                .build();
    }
    @Bean
    public Step step2(JobRepository jobRepository, PlatformTransactionManager transactionManager){
        return new StepBuilder("step2", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    System.out.println("****** STEP2 Start *****");
                    System.out.println("..................");
                    System.out.println("****** STEP2 End *****");
                    return RepeatStatus.FINISHED;
                })
                .transactionManager(transactionManager)
                .build();
    }
    @Bean
    public Step step3(JobRepository jobRepository, PlatformTransactionManager transactionManager){
        return new StepBuilder("step3", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    System.out.println("****** STEP3 Start *****");
                    System.out.println("..................");
                    System.out.println("****** STEP3 End *****");
                    return RepeatStatus.FINISHED;
                })
                .transactionManager(transactionManager)
                .build();
    }

    @Bean
    public Step step4(JobRepository jobRepository, PlatformTransactionManager transactionManager){
        return new StepBuilder("step4", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    System.out.println("****** STEP4 Start *****");
                    System.out.println("..................");
                    System.out.println("****** STEP4 End *****");
                    return RepeatStatus.FINISHED;
                })
                .transactionManager(transactionManager)
                .build();
    }

    @Bean
    public Step step5(JobRepository jobRepository, PlatformTransactionManager transactionManager){
        return new StepBuilder("step5", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    System.out.println("****** STEP5 Start *****");
                    System.out.println("..................");
                    System.out.println("****** STEP5 End *****");
                    return RepeatStatus.FINISHED;
                })
                .transactionManager(transactionManager)
                .build();
    }
    @Bean
    public Step step7(JobRepository jobRepository, PlatformTransactionManager transactionManager){
        return new StepBuilder("step7", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    System.out.println("****** STEP7 Start *****");
                    System.out.println("..................");
                    System.out.println("****** STEP7 End *****");
                    return RepeatStatus.FINISHED;
                })
                .transactionManager(transactionManager)
                .build();
    }
    @Bean
    public Step step6(JobRepository jobRepository, PlatformTransactionManager transactionManager){
        return new StepBuilder("step6", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    System.out.println("****** STEP6 Start *****");
                    System.out.println("..................");
                    System.out.println("****** STEP6 End *****");
                    return RepeatStatus.FINISHED;
                })
                .transactionManager(transactionManager)
                .build();
    }

    @Bean
    public Job sequentialJob(
            JobRepository jobRepository,
            Step step1, Step step2, Step step3, Step step4, Step step5, Step step6, Step step7
) {
        return new JobBuilder("sequentialJob", jobRepository)
                .start(step1)
                .next(step2)
                .next(step3)
                .next(step4)
                .next(step5)
                .build();
    }

    @Bean
    public TaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor =
                new ThreadPoolTaskExecutor();

        executor.setCorePoolSize(3);
        executor.setMaxPoolSize(3);
        executor.setQueueCapacity(10);
        executor.setThreadNamePrefix("batch-thread-");
        return executor;
    }

    @Bean
    public Flow flow1(Step step1) {
        return new FlowBuilder<SimpleFlow>("flow1")
                .start(step1)
                .build();
    }

    @Bean
    public Flow flow2(Step step2) {
        return new FlowBuilder<SimpleFlow>("flow2")
                .start(step2)
                .build();
    }

    @Bean
    public Flow flow3(Step step3) {
        return new FlowBuilder<SimpleFlow>("flow3")
                .start(step3)
                .build();
    }


    @Bean
    public Flow parallelFlow(
            Flow flow1,
            Flow flow2,
            Flow flow3,
            TaskExecutor taskExecutor) {

        return new FlowBuilder<SimpleFlow>("parallelFlow")
                .split(taskExecutor)
                .add(flow1, flow2, flow3)
                .build();
    }

    @Bean
    public Job parallelJob(
            JobRepository jobRepository,
            Flow parallelFlow) {

        return new JobBuilder("parallelJob", jobRepository)
                .start(parallelFlow)
                .end()
                .build();
    }


    @Bean
    public Job complexJob(
            JobRepository jobRepository,
            Step step1,
            Step step2,
            Step step3,
            Step step4,
            Step step5,
            Step step6,
            Step step7,
            TaskExecutor taskExecutor) {

        Flow debitFlow =
                new FlowBuilder<SimpleFlow>("debitFlow")
                        .start(step3)
                        .build();

        Flow creditFlow =
                new FlowBuilder<SimpleFlow>("creditFlow")
                        .start(step4)
                        .build();

        Flow canceledFlow =
                new FlowBuilder<SimpleFlow>("canceledFlow")
                        .start(step5)
                        .build();

        Flow parallelFlow =
                new FlowBuilder<SimpleFlow>("parallelFlow")
                        .split(taskExecutor)
                        .add(debitFlow, creditFlow, canceledFlow)
                        .build();

        return new JobBuilder("bankJob", jobRepository)
                .flow(step1)
                .next(step2)
                .next(parallelFlow)
                .next(step6)
                .next(step7)
                .end()
                .build();
    }

}
