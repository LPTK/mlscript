package hkmc2

import org.scalatest.ParallelTestExecution
import io.PlatformPath.given


object SlopDiffTestState extends DiffTestRunner.State:

  override def testDir = TestFolders.slopDiffDir(workingDir)

class SlopDiffTestRunner
  extends DiffTestRunnerBase(SlopDiffTestState)
  with ParallelTestExecution:

  override protected def createDiffMaker(
    path: os.Path, prelude: os.Path, predef: os.Path, name: String
  ): DiffMaker =
    if !path.startsWith(state.testDir / "descent") then super.createDiffMaker(path, prelude, predef, name)
    else new MainDiffMaker(state.workingDir.toString, path, prelude, predef, name):
      def cctx = SlopDiffTestState.cctx
      override protected def parseBlock(origin: Origin, tokens: syntax.Parser.LTL)(using Raise) =
        syntax.descent.DecentParser.parse(origin, tokens, raise)
