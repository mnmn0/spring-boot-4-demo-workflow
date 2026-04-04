import * as cdk from "aws-cdk-lib";
import { Construct } from "constructs";
import { Network } from "./constructs/network";
import { Database } from "./constructs/database";
import { EcsService } from "./constructs/ecs-service";
import { ApiGateway } from "./constructs/api-gateway";
import { Scheduler } from "./constructs/scheduler";

export class AppStack extends cdk.Stack {
  constructor(scope: Construct, id: string, props?: cdk.StackProps) {
    super(scope, id, props);

    const network = new Network(this, "Network");

    const database = new Database(this, "Database", {
      vpc: network.vpc,
    });

    const ecsService = new EcsService(this, "EcsService", {
      vpc: network.vpc,
      dbEndpointHostname: database.clusterEndpointHostname,
      dbSecret: database.secret,
    });

    database.securityGroup.addIngressRule(
      ecsService.securityGroup,
      cdk.aws_ec2.Port.tcp(5432),
    );

    new ApiGateway(this, "ApiGateway", {
      vpc: network.vpc,
      ecsSg: ecsService.securityGroup,
      discoveryService: ecsService.discoveryService,
    });

    new Scheduler(this, "Scheduler", {
      ecsClusterArn: ecsService.cluster.clusterArn,
      ecsServiceArn: ecsService.service.serviceArn,
    });
  }
}
