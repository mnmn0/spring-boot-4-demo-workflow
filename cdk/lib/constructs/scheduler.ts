import { Construct } from "constructs";
import * as cdk from "aws-cdk-lib";
import * as iam from "aws-cdk-lib/aws-iam";
import * as lambda from "aws-cdk-lib/aws-lambda";
import { NodejsFunction } from "aws-cdk-lib/aws-lambda-nodejs";
import * as scheduler from "aws-cdk-lib/aws-scheduler";
import * as path from "path";

export interface SchedulerProps {
  readonly ecsClusterArn: string;
  readonly ecsServiceArn: string;
}

export class Scheduler extends Construct {
  constructor(scope: Construct, id: string, props: SchedulerProps) {
    super(scope, id);

    const schedulerFn = new NodejsFunction(this, "SchedulerFn", {
      runtime: lambda.Runtime.NODEJS_22_X,
      architecture: lambda.Architecture.ARM_64,
      entry: path.join(__dirname, "../../lambda/scheduler/index.ts"),
      handler: "handler",
      timeout: cdk.Duration.seconds(30),
      environment: {
        CLUSTER_ARN: props.ecsClusterArn,
        SERVICE_ARN: props.ecsServiceArn,
      },
    });

    schedulerFn.addToRolePolicy(
      new iam.PolicyStatement({
        actions: ["ecs:UpdateService"],
        resources: [props.ecsServiceArn],
      }),
    );

    const schedulerRole = new iam.Role(this, "SchedulerRole", {
      assumedBy: new iam.ServicePrincipal("scheduler.amazonaws.com"),
    });
    schedulerFn.grantInvoke(schedulerRole);

    new scheduler.CfnSchedule(this, "ScaleUp", {
      scheduleExpression: "cron(0 9 ? * MON-FRI *)",
      scheduleExpressionTimezone: "Asia/Tokyo",
      flexibleTimeWindow: { mode: "OFF" },
      target: {
        arn: schedulerFn.functionArn,
        roleArn: schedulerRole.roleArn,
        input: JSON.stringify({ desiredCount: 1 }),
      },
    });

    new scheduler.CfnSchedule(this, "ScaleDown", {
      scheduleExpression: "cron(0 18 ? * MON-FRI *)",
      scheduleExpressionTimezone: "Asia/Tokyo",
      flexibleTimeWindow: { mode: "OFF" },
      target: {
        arn: schedulerFn.functionArn,
        roleArn: schedulerRole.roleArn,
        input: JSON.stringify({ desiredCount: 0 }),
      },
    });
  }
}
