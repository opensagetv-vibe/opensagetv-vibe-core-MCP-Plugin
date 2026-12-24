"""General catalog installer tool routing/guards; never mutate a real server."""
import ast
from pathlib import Path
import re
import unittest
from unittest.mock import Mock


class PluginInstallerTools(unittest.TestCase):
    def tool(self, name, caller):
        path=Path(__file__).resolve().parents[1]/"mcp/src/opensagetv_vibe_core_mcp/server.py"
        node=next(n for n in ast.parse(path.read_text()).body if isinstance(n,ast.FunctionDef) and n.name==name)
        self.assertEqual([ast.unparse(d) for d in node.decorator_list],["mcp.tool()"])
        node.decorator_list=[]
        ns={"_call":caller,"Any":object,"re":re}
        exec(compile(ast.Module(body=[node],type_ignores=[]),str(path),"exec"),ns)
        return ns[name]

    def test_catalog_inspection_and_server_routing(self):
        call=Mock(return_value={"plugins":[]})
        self.tool("sage_plugin_catalog",call)(query="FFmpeg",server="test",refresh=True)
        call.assert_called_once_with("plugin.catalog","test",query="FFmpeg",offset=0,limit=50,refresh=True)
        call.reset_mock()
        self.tool("sage_plugin_inspect",call)("third-party",server="windows")
        call.assert_called_once_with("plugin.inspect","windows",plugin_id="third-party",context="",refresh=False)
        call.reset_mock()
        self.tool("sage_plugin_inspect",call)("R5000 Tuning Mod")
        call.assert_called_once_with("plugin.inspect","",plugin_id="R5000 Tuning Mod",context="",refresh=False)

    def test_invalid_parameters_never_contact_server(self):
        call=Mock()
        catalog=self.tool("sage_plugin_catalog",call)
        for args in ({"limit":101},{"offset":-1},{"limit":True},{"refresh":"true"}):
            with self.assertRaises(ValueError):catalog(**args)
        inspect=self.tool("sage_plugin_inspect",call)
        for value in (None,"../plugin","file:///plugin.zip","id\n"):
            with self.assertRaises(ValueError):inspect(value)
        install=self.tool("sage_plugin_install",call)
        for override in ({"confirm":False},{"confirm":1},{"expected_version":"v1.0"},{"catalog_checkpoint":"short"},{"activate":"true"}):
            args=dict(plugin_id="any-plugin",expected_version="1.2.3.20261128.123456",catalog_checkpoint="a"*64,confirm=True)
            args.update(override)
            with self.assertRaises(ValueError):install(**args)
        call.assert_not_called()

    def test_install_and_poll_do_not_retry_or_hide_failures(self):
        call=Mock(return_value={"jobId":"b"*32,"phase":"installing"})
        install=self.tool("sage_plugin_install",call)
        result=install("local-plugin","1.2.3","a"*64,confirm=True,server="test")
        self.assertEqual(result["phase"],"installing")
        call.assert_called_once_with("plugin.install","test",plugin_id="local-plugin",expected_version="1.2.3",
                                    catalog_checkpoint="a"*64,context="",activate=True,confirm=True)
        call.reset_mock()
        self.tool("sage_plugin_install_status",call)("b"*32,server="test")
        call.assert_called_once_with("plugin.install_status","test",job_id="b"*32)
        call.side_effect=RuntimeError("Unknown install job")
        with self.assertRaises(RuntimeError):self.tool("sage_plugin_install_status",call)("b"*32)

    def test_uninstall_requires_confirmation_and_exact_version(self):
        call=Mock(return_value={"jobId":"c"*32,"phase":"removing"})
        uninstall=self.tool("sage_plugin_uninstall",call)
        for values in ({"confirm":False},{"confirm":1},{"expected_installed_version":"v1.0"},
                       {"plugin_id":"../invalid"},{"context":None}):
            args=dict(plugin_id="local-plugin",expected_installed_version="1.2.3",confirm=True)
            args.update(values)
            with self.assertRaises(ValueError):uninstall(**args)
        call.assert_not_called()
        result=uninstall("local-plugin","1.2.3",confirm=True,server="test")
        self.assertEqual(result["phase"],"removing")
        call.assert_called_once_with("plugin.uninstall","test",plugin_id="local-plugin",
                                     expected_installed_version="1.2.3",context="",confirm=True)
        call.reset_mock()
        self.tool("sage_plugin_uninstall_status",call)("c"*32,server="test")
        call.assert_called_once_with("plugin.uninstall_status","test",job_id="c"*32)
        with self.assertRaises(ValueError):self.tool("sage_plugin_uninstall_status",call)("invalid")


if __name__=="__main__":unittest.main()
