import { Construct } from "constructs";
import * as cdk from "aws-cdk-lib";
import * as ec2 from "aws-cdk-lib/aws-ec2";
import * as ecs from "aws-cdk-lib/aws-ecs";
import * as ecr_assets from "aws-cdk-lib/aws-ecr-assets";
import * as logs from "aws-cdk-lib/aws-logs";
import * as secretsmanager from "aws-cdk-lib/aws-secretsmanager";
import * as servicediscovery from "aws-cdk-lib/aws-servicediscovery";
import * as path from "path";

export interface EcsServiceProps {
  readonly vpc: ec2.IVpc;
  readonly dbEndpointHostname: string;
  readonly dbSecret: secretsmanager.ISecret;
}

export class EcsService extends Construct {
  public readonly cluster: ecs.ICluster;
  public readonly service: ecs.IService;
  public readonly securityGroup: ec2.ISecurityGroup;
  public readonly discoveryService: servicediscovery.IService;

  constructor(scope: Construct, id: string, props: EcsServiceProps) {
    super(scope, id);

    const cluster = new ecs.Cluster(this, "Cluster", {
      vpc: props.vpc,
      enableFargateCapacityProviders: true,
    });
    this.cluster = cluster;

    const namespace = new servicediscovery.PrivateDnsNamespace(
      this,
      "Namespace",
      {
        vpc: props.vpc,
        name: "internal",
      },
    );

    const discoveryService = namespace.createService("DiscoveryService", {
      dnsRecordType: servicediscovery.DnsRecordType.SRV,
      dnsTtl: cdk.Duration.seconds(15),
      customHealthCheck: {
        failureThreshold: 1,
      },
    });
    this.discoveryService = discoveryService;

    const dockerImage = new ecr_assets.DockerImageAsset(this, "AppImage", {
      directory: path.join(__dirname, "../../../app"),
      platform: ecr_assets.Platform.LINUX_ARM64,
    });

    const taskDefinition = new ecs.FargateTaskDefinition(this, "TaskDef", {
      cpu: 256,
      memoryLimitMiB: 512,
      runtimePlatform: {
        cpuArchitecture: ecs.CpuArchitecture.ARM64,
        operatingSystemFamily: ecs.OperatingSystemFamily.LINUX,
      },
    });

    taskDefinition.addContainer("AppContainer", {
      image: ecs.ContainerImage.fromDockerImageAsset(dockerImage),
      portMappings: [{ containerPort: 8080 }],
      environment: {
        SPRING_PROFILES_ACTIVE: "production",
        DATABASE_URL: `jdbc:postgresql://${props.dbEndpointHostname}:5432/spring_boot_template`,
      },
      secrets: {
        DATABASE_USERNAME: ecs.Secret.fromSecretsManager(
          props.dbSecret,
          "username",
        ),
        DATABASE_PASSWORD: ecs.Secret.fromSecretsManager(
          props.dbSecret,
          "password",
        ),
      },
      logging: ecs.LogDrivers.awsLogs({
        streamPrefix: "springboot-app",
        logGroup: new logs.LogGroup(this, "AppLogGroup", {
          logGroupName: "/ecs/springboot-app",
          retention: logs.RetentionDays.ONE_WEEK,
          removalPolicy: cdk.RemovalPolicy.DESTROY,
        }),
      }),
    });

    const securityGroup = new ec2.SecurityGroup(this, "EcsSg", {
      vpc: props.vpc,
      description: "ECS Fargate tasks",
    });
    this.securityGroup = securityGroup;

    const service = new ecs.FargateService(this, "Service", {
      cluster,
      taskDefinition,
      desiredCount: 1,
      securityGroups: [securityGroup],
      vpcSubnets: { subnetType: ec2.SubnetType.PUBLIC },
      assignPublicIp: true,
      capacityProviderStrategies: [
        {
          capacityProvider: "FARGATE_SPOT",
          weight: 4,
        },
        {
          capacityProvider: "FARGATE",
          weight: 1,
        },
      ],
      circuitBreaker: { enable: true, rollback: true },
      minHealthyPercent: 0,
      maxHealthyPercent: 200,
      enableExecuteCommand: true,
      healthCheckGracePeriod: cdk.Duration.seconds(120),
    });
    this.service = service;

    service.associateCloudMapService({
      service: discoveryService,
      containerPort: 8080,
    });
  }
}
