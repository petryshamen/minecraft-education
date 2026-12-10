import json,pathlib,sys,unittest
root=pathlib.Path(__file__).parent
suite=unittest.defaultTestLoader.discover(str(root),pattern="test_lab.py")
result=unittest.TextTestRunner(verbosity=2).run(suite)
out=root/"build";out.mkdir(exist_ok=True)
(out/"UNIT-TESTS.json").write_text(json.dumps({"tests":result.testsRun,"failures":len(result.failures),"errors":len(result.errors),"success":result.wasSuccessful()},indent=2))
sys.exit(0 if result.wasSuccessful() else 1)
