#  StudyMatch OWASP ZAP scan 

##  Sites: http://127.0.0.1:8080 http://127.0.0.1:5173 

###  Generated on Sun, 6 Dec 2026 21:58:29 

###  ZAP Version: 2.16.1 

####  ZAP by [Checkmarx](https://checkmarx.com/)

### Summary of Alerts

Risk Level | Number of Alerts  
---|---  
High |  1  
Medium |  4  
Low |  3  
Informational |  6  
False Positives: |  0  
  
### Summary of Sequences

For each step: result (Pass/Fail) - risk (of highest alert(s) for the step, if any).

### Alerts

Name | Risk Level | Number of Instances  
---|---|---  
Path Traversal | High | 1  
Buffer Overflow | Medium | 4  
Content Security Policy (CSP) Header Not Set | Medium | 45  
Format String Error | Medium | 2  
Missing Anti-clickjacking Header | Medium | 45  
Cross Site Scripting Weakness (Persistent in JSON Response) | Low | 3  
Timestamp Disclosure - Unix | Low | 2  
X-Content-Type-Options Header Missing | Low | 154  
Authentication Request Identified | Informational | 10  
Information Disclosure - Sensitive Information in URL | Informational | 1  
Information Disclosure - Suspicious Comments | Informational | 26  
Modern Web Application | Informational | 45  
Session Management Response Identified | Informational | 7  
User Agent Fuzzer | Informational | 396  
  
### Alert Detail

High | Path Traversal  
---|---  
Description |  The Path Traversal attack technique allows an attacker access to files, directories, and commands that potentially reside outside the web document root directory. An attacker may manipulate a URL in such a way that the web site will execute or reveal the contents of arbitrary files anywhere on the web server. Any device that exposes an HTTP-based interface is potentially vulnerable to Path Traversal.   
Most web sites restrict user access to a specific portion of the file-system, typically called the "web document root" or "CGI root" directory. These directories contain the files intended for user access and the executable necessary to drive web application functionality. To access files or execute commands anywhere on the file-system, Path Traversal attacks will utilize the ability of special-characters sequences.   
The most basic Path Traversal attack uses the "../" special-character sequence to alter the resource location requested in the URL. Although most popular web servers will prevent this technique from escaping the web document root, alternate encodings of the "../" sequence may help bypass the security filters. These method variations include valid and invalid Unicode-encoding ("..%u2216" or "..%c0%af") of the forward slash character, backslash characters ("..\") on Windows-based servers, URL encoded characters "%2e%2e%2f"), and double URL encoding ("..%255c") of the backslash character.   
Even if the web server properly restricts Path Traversal attempts in the URL path, a web application itself may still be vulnerable due to improper handling of user-supplied input. This is a common problem of web applications that use template mechanisms or load static text from files. In variations of the attack, the original URL parameter value is substituted with the file name of one of the web application's dynamic scripts. Consequently, the results can reveal source code because the file is interpreted as text instead of an executable script. These techniques often employ additional special characters such as the dot (".") to reveal the listing of the current working directory, or "%00" NULL characters in order to bypass rudimentary file extension checks.  
URL | <http://127.0.0.1:8080/api/users>  
Method | POST  
Parameter | email  
Attack | users  
Evidence |   
Other Info |   
Instances | 1  
Solution |  Assume all input is malicious. Use an "accept known good" input validation strategy, i.e., use an allow list of acceptable inputs that strictly conform to specifications. Reject any input that does not strictly conform to specifications, or transform it into something that does. Do not rely exclusively on looking for malicious or malformed inputs (i.e., do not rely on a deny list). However, deny lists can be useful for detecting potential attacks or determining which inputs are so malformed that they should be rejected outright.   
When performing input validation, consider all potentially relevant properties, including length, type of input, the full range of acceptable values, missing or extra inputs, syntax, consistency across related fields, and conformance to business rules. As an example of business rule logic, "boat" may be syntactically valid because it only contains alphanumeric characters, but it is not valid if you are expecting colors such as "red" or "blue."   
For filenames, use stringent allow lists that limit the character set to be used. If feasible, only allow a single "." character in the filename to avoid weaknesses, and exclude directory separators such as "/". Use an allow list of allowable file extensions.   
Warning: if you attempt to cleanse your data, then do so that the end result is not in the form that can be dangerous. A sanitizing mechanism can remove characters such as '.' and ';' which may be required for some exploits. An attacker can try to fool the sanitizing mechanism into "cleaning" data into a dangerous form. Suppose the attacker injects a '.' inside a filename (e.g. "sensi.tiveFile") and the sanitizing mechanism removes the character resulting in the valid filename, "sensitiveFile". If the input data are now assumed to be safe, then the file may be compromised.    
Inputs should be decoded and canonicalized to the application's current internal representation before being validated. Make sure that your application does not decode the same input twice. Such errors could be used to bypass allow list schemes by introducing dangerous inputs after they have been checked.   
Use a built-in path canonicalization function (such as realpath() in C) that produces the canonical version of the pathname, which effectively removes ".." sequences and symbolic links.   
Run your code using the lowest privileges that are required to accomplish the necessary tasks. If possible, create isolated accounts with limited privileges that are only used for a single task. That way, a successful attack will not immediately give the attacker access to the rest of the software or its environment. For example, database applications rarely need to run as the database administrator, especially in day-to-day operations.   
When the set of acceptable objects, such as filenames or URLs, is limited or known, create a mapping from a set of fixed input values (such as numeric IDs) to the actual filenames or URLs, and reject all other inputs.   
Run your code in a "jail" or similar sandbox environment that enforces strict boundaries between the process and the operating system. This may effectively restrict which files can be accessed in a particular directory or which commands can be executed by your software.   
OS-level examples include the Unix chroot jail, AppArmor, and SELinux. In general, managed code may provide some protection. For example, java.io.FilePermission in the Java SecurityManager allows you to specify restrictions on file operations.   
This may not be a feasible solution, and it only limits the impact to the operating system; the rest of your application may still be subject to compromise.  
Reference |  <https://owasp.org/www-community/attacks/Path_Traversal>   
<https://cwe.mitre.org/data/definitions/22.html>  
CWE Id | [22](https://cwe.mitre.org/data/definitions/22.html)  
WASC Id | 33  
Plugin Id | [6](https://www.zaproxy.org/docs/alerts/6/)  
  
Medium | Buffer Overflow  
---|---  
Description |  Buffer overflow errors are characterized by the overwriting of memory spaces of the background web process, which should have never been modified intentionally or unintentionally. Overwriting values of the IP (Instruction Pointer), BP (Base Pointer) and other registers causes exceptions, segmentation faults, and other process errors to occur. Usually these errors end execution of the application in an unexpected way.  
URL | <http://127.0.0.1:8080/api/users>  
Method | POST  
Parameter | email  
Attack | HcxsJEeyXOAlKjwRmiPSigECokPlvYadFmwJmJdkvbTQNMkkJyBHkpgMuLrZBPHyvuTEAoiymDJpQsfomRIGZPwsoPILDjmYjIDooHfvYLGFpZFVwUsGwLqlIUydJdhbWHehIqqKBclReYOLjkdWWvRbceFIKfktpHUXILTosRGCVKPqjoUVBsKiZEQRIpCaDRXVisOUhaEPXxgClbWLKcbgMFunbEYmXXGmIYKIAmdirhubXrFMjyqsNsqfnOKpNbwyEweswgyHWWOJvCOiHZjniFGCMEEbIMWJvYVnhwhmfRGEvFHhPnQkUofukrkIXjDwwNxXpvVbKLgSDMETxfRSivnUDsusehtCPXZUwHVUMMXVKAuwGnRIyIJdIZuBNqLDAgYFlLZueIinhrfoqLWiBUIgjUbbKPBJqPMUnNWxcPUjIqCkaIsFOuOHfkilxHXObabjloAKvkSUbDtdRyxUJBDpkDUOuWgCYlPnXBVmCKbDfHSgjDjtbsYVUVJZogEcajKjrMYXcyVwDcxwLVBsMUwxZEIdSRAFfglpcIXONZdMMNNTxcKpxjTCaCxLpehHvEpWsvWTJlPSZdDTTikJNnbplTruceIQuyKTGRNWBlVLfLUTxMfYvYEBiiFQqBrQNmjEwqwnCBdXwMnJYiYfrHJoYhwXtXaWSieDfyrpyoxOJBuVoGHLFKpBqQUvFiqCImTkgayTuPluliByCNjaJCaojDHHurmWcZXgmoBDXWVVeBBhiDiwtagCWyZikjQMjfTRiMVYdHvgaDBPIxPNrSihhTQXhvhYwwtZlonhFbBoNkTaZkiSfYkoQwgvQThRFnfYmcmNohZXitFgussRLcwGokgSUOugysuMVReQDGhrjjClRQGjZmSgcDAXnCHZKpQnkEnGWTeADXgtWqeUXEHrRVEXRMNhVrQIeAemgfJSuNxrYMeVmTypqBirFnNXEGaRMbHUGUvnjOfiVtIPNGGxXxLLQZFUdcxRdMlwnWnEIAwfKGWxaxkOkMNiYShTNTTAqNKrMMWyZXlrVXacVkkUJyKHachxyqTJGoYjTVtwlDemZkYmOxINOVgjPwEumtqQSbbxbLlDgAMZFDhKeUoJoviBYguhqPmPbSDluDkTWSWrNaCpiGbyKOAEfVXRltJliqiKdDgPKYoDHHnsVKvypZnppuSkeMMdOAKAAOGoWIfQeSgbcKDfPFnimyCSfSkAvhWxsJYFRVkIGEIuxRmLwkHECgQgYdDorCVsZpkkHBNSDSOeEfVVVDyfMwGsydhDdqjNxSmsCqBpCXZdQTXDLMumJLUIuXKUDPhBOEQdUPycaRekorHxjEnUUYPLigHovcZdxjdEvBuTdMZfXuSHDpxZZsswufyyYbamIyfrapEqVmvOUkSoHlynCNPSfjWSfAvYoJLeZrdeweUkOvTlEnjoDPFeZQFAobeaoWdTbiOagdoLhMShwvRsycfIboquLhBmnkIXUhpJpWUKcqUGgVVmhncPIJixWvvQFeLetnMkbnHdhEKgdQYbekfZjdbGAoUvRqgvfaTTcWHeoCSsWltpBwbUdejiUqCZRhyUrgNGRqkcXUAQJrCEXYsAlmuvulZaCFwudPkAwuKpWPOZCaDgZZPseGNTsnkSYITKyZKvimbTbgXVXfEJrtLANlDhYEGYrkTxEAAhhIePnYDTseWWwvkqhIqRuSrkOUSFbrQwPxiKbiVCcOEfJlVShSQYFagBIjbSYDQCvEFpMWGqAQnZYixTVHCaYsUwfocKoiZfANaHEpcNKrdXSiKJHrfCupPyWQhIcYNCfsURCNCtEoqSjDckpWDXbocAQFRDrZJUVrsmOsjOAjuSNdRLBMetlmEEbYgCVPebwjPfcXtoKCLsbFqMGRgdRRQVgeAuCQViCIlMgEgBlPKIrsCogEVfVjmwPRvMGOUvDkEJCQpQMUiXnxrRUYAkuRyDXxQOdDIwBsUStIUqvTIFJSTtQdPbFMqWHCrXgGurBGhCcuRKZjkEKTHokXsEVUvEKFeDLwoyXxRsKfrJaVUVEBWRQRQmHSTkBVbiTFcLhSupJhAPLyoZwUyUTeykBFLLpHROJQBh  
Evidence | Connection: close  
Other Info | Potential Buffer Overflow. The script closed the connection and threw a 500 Internal Server Error.  
URL | <http://127.0.0.1:8080/api/users>  
Method | POST  
Parameter | email  
Attack | hENomilJMdhZfqBMkEBpFkqHdGisDVvRCcnbyHxeEPAraJbeRDpheIgALRjmuAHTnbNBkfJwugpqIfOkvySYaplZFuOdAqbinewojDxiOAYdtHWxlltwnXQILLeOCmTctfJvPHwZQEBglHqJpRbGskfayDHqIFousxYsptnvSVVtZOwZJPcfGLNfkTBRCaUUuZkshKsSCiJThWvreRQVMbXIWxUeCUndEnPiavgylRhtIGGyPKbliRJBtloHtrbyfTDeZWrMCfucnHVNTeWdNruINWQdwiQPTKAFmDUfLLeQaJHOirYTnEBKXxGdPyXOFkhNAFNFoZEpSnAkjDCMCANyJsUAMKApVJnRPqdxIAVndsiuRrFgNLPkGVVbjDSxDnoXgLYNtWFVIkklhoSAPhFLHVVRlbrVlpCBspscifkJfDdNHqcMcLigkyJWnTFfADkPulefMJmOaQtwwpVMmFIiOmeeHjgjtBZwbFQfFHjIAVyTPwQUfJfccaYsILjhYuthDdKoELXahOfWqPmeCXGJSMcVUnHvkZrWHFJZqfErhXTyCMcZOSgAnpyUanPTxZyrtBLGescYcHpNNGnKoyXicnBLnctZSVgYfIHEQPvRuixtHfMSTTXipfObQpfAJtEIoxUqWadkOMqsxJEQmFWIQvniKfwUXrvJhVZMRpQLQXcwrdHXutHyGqomtEwgKgVgGmNJQDmaDOJnpqdBMAsELEuyrXRVmpTpjjgUVUswkQAkWqOVJLFJVmcwQMGcggqRUYikKZBQLANxxwkCqksvZFPoMDwlauBoSaknGdDaTWmNjGdliWUaSxEGJWlaHFsJWpJhBaLgHmqBdtpIbbsCCUdnQyUUmEkiupyoESkgTfGGHLwrFNImsDbdRUylUjLjlChpramsElPiEWxyjyCQjrZEPZptNeqwfvLuGYICYKGUICuwinbgmWUHIjoqxlMslnhduLldeadDrcvOQjkYbcqtyETsXXZmkoZvbVODHyHLTOincoWFRGkGBWBGOWtdBDXqByYRMVNIhGZVWsJDsVuwgrMGGdBkgfgxhNDrqWpyBLuoypdcTiEnBhNAeVidXGmeetIMHbLjEGGwxhMClLbxJmVckyAQKePsEGnesbUtlIfqRqVXbILemDoNQJfQAsFyBuTfOVggFbRwwASYQfZweivdRDGhhYXbOqhdRKstuuAljQAbhSrUbOXqWCddnIjolfXfMayQNfRkycVyuspSUEiNsbZbZnuVFEVwYRREyAPZWnRCnNDsjDOXAYdIOAbjVsknhwbIQKegrxTbyantgeKnXvduxyjVMmqjuRYyLSbcqTqkILxjjpHcJVYCYJGLBQQnBhhcHgtQTvgKUjtGJxwAMhluEpeBgmHBZbDQokSdVMUoIdoOlVrOTGDeetVgvXdBHoIgqUdnethHPXxiabSVXHJuCYQOshOCYsvUIkZPPWJwsacYnjtWlYRxSfxcEDuGJetCJPojJRFUbNSlbTwBqfbgutecmenAngZNywrHPDXtZVxxnXAKnWUaiuolTYbYfJDqRUPnlXFpRMKjNvwlhyJINJThsjsjJeaFoJUbGsEgNDNiXmouvDxDyeEpvWovnYfScxyPCnSAuOPkjeCqHWXXoRXqELQBtMOKnkXBgBTioMLwujSmNZStGZAmLUKXPsIsnUkYImhFxCNUKuJHTSpGvCrCreeoyrChWbnMevYyRrEvfnVgemIvpCFnLMvkVrMvjAvaEgOIpNNNNQyncAUMgLoUPiTIligLpDTLKsiXRNwBYWBtDFWRgkDaBeNrTOukwkpDPgeYUEPJKlKZLIVtGLrgrLSVPjksBiXCmWcGIIHKlBiWYVEoHvvyiXwVcXJMyvkWIyrlYmiaDlNgYuSydfuOAvuDuGfAlAQRcnKQQQCmbMsxurfLCIHtFvAvMgMGrdUHbKQUjQiGQuKnGcaGsJvkCtluKjwDUGKumvghPibdbeXmqfQopmHTwgCIcBHxwKVJSGyZiZoIYHZLjFRkGrUkZedHBfLVJhCpqNJLgxfNttSSfjDiJyjTZOxFCdjpqUnWmpRoSQrCJFdjbKswkBuUFpVZYOEbnbXj  
Evidence | Connection: close  
Other Info | Potential Buffer Overflow. The script closed the connection and threw a 500 Internal Server Error.  
URL | <http://127.0.0.1:8080/api/users/5>  
Method | PUT  
Parameter | name  
Attack | xZZtuGdXkZQfuONbTHnVpsujvEDSdWXLTBfehRUaKtMfkZheXeYpOuJpSLjqFxcqhOSMxhuoHipEevcMbXgZkVUgCVlDSmPFKNdoyJNIyBmHUSNNyieWQnHKZDNRcffKUkwVcpnFxScHMwXgIMdvtYtGYwVBnMubidjhuyvZoMRbWUIeKdodiGPBjZaTvLJmVlOayNKKasZGaPFJFtrwjeRFqAXLEBNkEoZllZmwmLbEgXrkDPpcZHCuYEbGPjBeVFVLkAEdFyiuGtEeRwNUBSOOZOetAVbebTrsRMEOHxbYcHuxdTMRGDxDlJXYYOeFNyabgSweNucVijWmiktnTpNcVGAMvrfeiHDFCLHtBBEYqoBmTHHdpKqxYrwQwwfSYKDkfBhImHTrgEKIyjbpJRPPtobaUGqKTnMYeTsrXnjntIMITiAreXLiKbYTIXFChJcYeTDoKFbhJVWuhtMIXBuaqvuFminbBcMSQlYrkYhtofcGrBIDeejAwiZejFnHJTvkjvtkQnWePpNKAIsCGQURScomPXKFngZQuuynTWJnlUQxdcRdxPAOkAwhurcUQTwvGxdqWPHrDIVqLHFNItnlxMJtrTaxcDBuIOuoFudpiBZQAJXquHsuHbLTrbTDRhiOCnCcIoIojenXhpOsqsRoPcutHwWZAEimpgJnsvCxWZaWfYGYEElSGavYYBxQMwHOjkKcfjCAawqurwSwfJqElsRUDGfkoeRhaoilcZlKblwvCnaCQAdaKXtuOxGuGsbyrKtFhGtnqTDtXRIcoGgiEYpQSvCgXycoYKhZjMiqIgZJDolVZRCkTLAlfrMhUvCXqRWOLDEvMWGurjKihLIhnQiODbERksQPgqgFQReEfnqWGBcQrEsHcHNZeaVDKKviqLInkhIlEUkWklIJsmirJRGkmvGUlmqbbFslLXrGONiNMZsvtGdnkMUBXJvxdZXBUvGcFDHaYZWPVPhDYbDCwNpuviGqfSlbWoxwVEqIViAeliuMXKWWXfNOZFcYZqasoBWnDjauweTeZCEZbLGxVNUMxtYEAJlbDBUAxCICTDpCFTiNOuUixSSqiHaQlPMmplMJJbGYNJqnPgPOwpfwkdRbBTqTYokBKAJNvejoaaOBHoRpSvxFRBBXWHpBIDnEkRbSuTfQtWqFgWAPTjdhwugRElNASTygGWXvccRLZfkTgUiFDVKohTHMWHOVNrBDZivkKloRtyGmcQEbkLesibDBvKTSCAoQjiaBZjRXVdovEgnULmwqMGGaOJEGRNyTqXgBearvsePYEsIcedIOLskadbSebBCLirYUvpsHlfQAuHBAMlAFYAfshWvCgsKmdRNejHjKOyGSWugowtmlvxHaANcivxXPsUHagyvDGoNIOlMHJIumWYcHIohoJCvXIkOVhLByfnmdQPkalIPTuWavVMMwQWGXFYBuQQmMSUFpRjnEUTCSsIlhwxGhVNTsycVgMfWxXvnQPVetaaySWwuPKbFHuPOWfqywoICxagSDdWwyWyHtNmVcDoIwOyJkaEilkQsMAYpcrVrexQonXjHlVeoWtSuYkSawsGyPkSrMFgVHGWAtQdcdDLtjjYbTgIqnwIBAtKrohhrdXTIKrQWlCHFUELIwYmQTmMDRlfVwbFnNuQPLxPTYRoExSjsLYxGBBjmsRpkuAwXriMlGtwqBdOLsfSVSQluoMRkTcwNclCoJxENtItPqmFTPvVkHJTFexhHjVPNmcUdvlBGiiZBnxajJIQHfUvuqBGCOKOZPWWAtIrPurBdrRhjoYdnjUcOuPVuOqKpbnyAlJkWjNfKYJfwhReCSSdQSdEMJEFQIrTmaxSnamMLyrprddJIhSPNEeYcUqkKiKJaxSPiCHuBHrjVjBHHWcdQAXiuHtCDFeeuHfoHRaDrmkVYMhryUuVwVJLuMJRChUxkkEUrLgqibfENXQQZXvAuwLNbsOJouqkdkJZgIVFYcyyLmSKcVIngUEktcapFFJgvmmVFygfHLwlxwUKlSHTDkudsKUenfashcvEZRjVthnRpxiICyUuhBNBfsVMMTBTpjWHMVVaxkDFNwrXidjcHFQYHeAoiliTQp  
Evidence | Connection: close  
Other Info | Potential Buffer Overflow. The script closed the connection and threw a 500 Internal Server Error.  
URL | <http://127.0.0.1:8080/api/users/5/password>  
Method | PUT  
Parameter | password  
Attack | abmsXiTeFIHZfVCIlGfHaTjMNgUZNUFejTOJWRDERcVPKQTocBmXmuKvgnNEJkCQaqvBfEKxmrNJhLlEAmYCIUdPCoLerUGUqTLEEtqgkOPNubRcRsjZxPGbOlDLqFWBPYNeLGqkmmfvGehiqfGdirUkCeQyuFllseVFPBZWZrLMxuEvIJebRKxFcgCLFCWXKciUXPxNKoiZTvuMpoSTepxBeeHrgxwaxqQipCCUVaqsoTMSLcmCRGdcVEEcYlnOtovkqFGdualCdHkolrvSiWiPCtVPGtOoaZxrofJRhnxHxpeHiIBMBBQdJraFLLXXOmbZCjrpmLngjvPSdkyHOAeeSbTtdljxFRgYdnsWgTkbuqtEkFFywisDJLasuPYBcsaffKdxJmFyNLOGgwHSvuOymrlVQAkimTZgOAvdJwvpPFGuydcxgRwlEXVTjVPHwEictIoIRqpSJVBCCCAraqmkBFapMTxxxbfQUryFPLxlHpAxokbHfhtIguBCXvlWTHJiQJfZivkXHXeswLMadxuRgRCmgvZZMbMHwRNKyxUQiZpCWeXwfbwJAFMeYPSAtwIyUyBSvLdUBHAKXvOxOVoOjyrWFmJePVHGJXkNyBbkNbwkfRYnydQdbxajUMaETnBNYwDfRJsfnFkmnJZYkHyUiRvTlIQblSKovkxWwlDhAdFoiujdGIYIHZATZVSoKELQhlbRiRYmDwKrEXEGalmHHnNVNydADCnQRbdvvSOfmliYKMNPuCrMpPMgMnqqSSPOOoLNZBLTISsQmXqpZlxmtWxPlHJNQQIGyMsabIeiaFEdqYNRWjpOfKYFPTJjoaEbxaVqYAoCJvLLwwxQsXRajMiSMuNOcFngJTwEvTgvYwHifffjjOgdZFkisIIEKgZbkeBlHQDIMSeKEOGrRayjdCYmpYSeMwaNGfXCLqPCkvpiJaHjBSCgMnbpWXOtYZEXBPRdkKQAZqOdasCSMxeMLXNdMHaAmwsEIkLauDeJEyheiSwRiRScDjARiNGqvGXSDXjNJYlwiHfbWTZrjkZiUVxJUFauZPOmkgtVvZkanIYgvKyKnbdPBmGpeFykIyyMkaYInKfkGVVyblmAEYHgKDMnSbLllFfwpmQTqNbmaZcDCxkhXdohrnFCtLLQiINRDhuNodXvGADkdMkepacPmkwMfAXTyuVKsqaHEQSpPgEgrPyxsvEcuXAqIDFygPlvwbXOeunkutNBPhsepHPHJVFCaWYmnAMrphKEvWgjVtWysITKvTYpesdeWkJUUrwCwkhUTGWBLsqVTsPJUNntBCKlkgxEmvMUpyeaWdbgJOAKRLLNdvbahpbOHMNDVwdtfInjHFRfeNNelruLRvKNlEZlWwuyKcOmshvoKdUMUgxPKUaWBApFEbiFKFjecgfthanZVXsyKIBTnvHeUIFsMWnkUdjAXLuOOhBJHCaGKVaVckXhUeGYexrXbfbJVSRYVTCAVgTTniXUohYKaDAZfCTpMLLtTqaXxpFydWsuwPXQxaKFbPiFMHfXxmguLFoMZfVYukNOutjylenFIVjcEmdHTMXfqiJjNTYvvFQgolqfbhiLyTfsmPYDjurZhlYoEfUVjUSETiCbjyNwRqYxGfOVwcAJBTSqqciHseNsoteKAXARVjPlEvblBSFPCCISvMJUIumujfgFAQOEWwJcTwAuJAbvgnqSnckAkrCCmdPXvrBYuAeAksXOTlBAecWmSZfYKGRNecGqsHVXtOEopldUIXWbQvJsbIaMPtnTSwBSaqoSstuCrkCadiMsoeiqeFTZnwEYdNebJvMbkxNTnKMnFUiSsIEyooBfIfaVBGCyXMeVlIhTarXyyWMyTfwBXIJbcOuVXPEEotHBASvlDiwcSRgIghppeVmAfrveEuKpFiAiWQMgaTAoeGXlOBEarNpexngSIBVDjxSQbrGttaOGvdeaWpQmYxMlmRrXJkXDhodqhmAjGfRPeijHJwwLkqrAwdYmHwMVoBkAUHGnDQLHeGjyOMvUIINfnPJlcLmPgFinLnCQlSOrZSpAYfQRMvWGTdrPwaZCldCrANuslefExmebrmoGJUvSmZNSMAAtexXg  
Evidence | Connection: close  
Other Info | Potential Buffer Overflow. The script closed the connection and threw a 500 Internal Server Error.  
Instances | 4  
Solution |  Rewrite the background program using proper return length checking. This will require a recompile of the background executable.  
Reference |  <https://owasp.org/www-community/attacks/Buffer_overflow_attack>  
CWE Id | [120](https://cwe.mitre.org/data/definitions/120.html)  
WASC Id | 7  
Plugin Id | [30001](https://www.zaproxy.org/docs/alerts/30001/)  
  
Medium | Content Security Policy (CSP) Header Not Set  
---|---  
Description |  Content Security Policy (CSP) is an added layer of security that helps to detect and mitigate certain types of attacks, including Cross Site Scripting (XSS) and data injection attacks. These attacks are used for everything from data theft to site defacement or distribution of malware. CSP provides a set of standard HTTP headers that allow website owners to declare approved sources of content that browsers should be allowed to load on that page — covered types are JavaScript, CSS, HTML frames, fonts, images and embeddable objects such as Java applets, ActiveX, audio and video files.  
URL | <http://127.0.0.1:5173>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/403>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/?token=mnQDWJo95O4e>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/@vite>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/academic-skills>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/admin>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/admin/academics>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/admin/users>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/dashboard>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/formations>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/formations/1>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/formations/new>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/login>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/me>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/me/activities>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/me/goals>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/me/history>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/me/portfolio>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/me/profile>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/me/profile/edit>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/node_modules>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/node_modules/.vite>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/node_modules/@fontsource>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/node_modules/@fontsource/inter/files>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/node_modules/vite/dist>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/node_modules/vite/dist/client>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/robots.txt>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/sitemap.xml>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/src>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/src/api>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/src/components>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/src/components/ui>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/src/context>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/src/hooks>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/src/pages>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/src/theme>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/src/utils>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/students>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/students/1>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/students/1/edit>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/students/1/goals>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/students/1/history>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/students/1/portfolio>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/students/1/profile>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/students/new>  
Method | GET  
Parameter |   
Attack |   
Evidence |   
Other Info |   
Instances | 45  
Solution |  Ensure that your web server, application server, load balancer, etc. is configured to set the Content-Security-Policy header.  
Reference |  <https://developer.mozilla.org/en-US/docs/Web/Security/CSP/Introducing_Content_Security_Policy>   
<https://cheatsheetseries.owasp.org/cheatsheets/Content_Security_Policy_Cheat_Sheet.html>   
<https://www.w3.org/TR/CSP/>   
<https://w3c.github.io/webappsec-csp/>   
<https://web.dev/articles/csp>   
<https://caniuse.com/#feat=contentsecuritypolicy>   
<https://content-security-policy.com/>  
CWE Id | [693](https://cwe.mitre.org/data/definitions/693.html)  
WASC Id | 15  
Plugin Id | [10038](https://www.zaproxy.org/docs/alerts/10038/)  
  
Medium | Format String Error  
---|---  
Description |  A Format String error occurs when the submitted data of an input string is evaluated as a command by the application.  
URL | <http://127.0.0.1:8080/api/users>  
Method | POST  
Parameter | email  
Attack | ZAP %1!s%2!s%3!s%4!s%5!s%6!s%7!s%8!s%9!s%10!s%11!s%12!s%13!s%14!s%15!s%16!s%17!s%18!s%19!s%20!s%21!n%22!n%23!n%24!n%25!n%26!n%27!n%28!n%29!n%30!n%31!n%32!n%33!n%34!n%35!n%36!n%37!n%38!n%39!n%40!n   
Evidence |   
Other Info | Potential Format String Error. The script closed the connection on a Microsoft format string error.  
URL | <http://127.0.0.1:8080/api/users/5/password>  
Method | PUT  
Parameter | password  
Attack | ZAP%n%s%n%s%n%s%n%s%n%s%n%s%n%s%n%s%n%s%n%s%n%s%n%s%n%s%n%s%n%s%n%s%n%s%n%s%n%s%n%s   
Evidence |   
Other Info | Potential Format String Error. The script closed the connection on a /%s.  
Instances | 2  
Solution |  Rewrite the background program using proper deletion of bad character strings. This will require a recompile of the background executable.  
Reference |  <https://owasp.org/www-community/attacks/Format_string_attack>  
CWE Id | [134](https://cwe.mitre.org/data/definitions/134.html)  
WASC Id | 6  
Plugin Id | [30002](https://www.zaproxy.org/docs/alerts/30002/)  
  
Medium | Missing Anti-clickjacking Header  
---|---  
Description |  The response does not protect against 'ClickJacking' attacks. It should include either Content-Security-Policy with 'frame-ancestors' directive or X-Frame-Options.  
URL | <http://127.0.0.1:5173>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/403>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/?token=mnQDWJo95O4e>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/@vite>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/academic-skills>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/admin>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/admin/academics>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/admin/users>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/dashboard>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/formations>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/formations/1>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/formations/new>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/login>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/me>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/me/activities>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/me/goals>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/me/history>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/me/portfolio>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/me/profile>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/me/profile/edit>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/node_modules>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/node_modules/.vite>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/node_modules/@fontsource>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/node_modules/@fontsource/inter/files>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/node_modules/vite/dist>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/node_modules/vite/dist/client>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/robots.txt>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/sitemap.xml>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/src>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/src/api>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/src/components>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/src/components/ui>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/src/context>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/src/hooks>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/src/pages>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/src/theme>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/src/utils>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/students>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/students/1>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/students/1/edit>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/students/1/goals>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/students/1/history>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/students/1/portfolio>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/students/1/profile>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
URL | <http://127.0.0.1:5173/students/new>  
Method | GET  
Parameter | x-frame-options  
Attack |   
Evidence |   
Other Info |   
Instances | 45  
Solution |  Modern Web browsers support the Content-Security-Policy and X-Frame-Options HTTP headers. Ensure one of them is set on all web pages returned by your site/app.   
If you expect the page to be framed only by pages on your server (e.g. it's part of a FRAMESET) then you'll want to use SAMEORIGIN, otherwise if you never expect the page to be framed, you should use DENY. Alternatively consider implementing Content Security Policy's "frame-ancestors" directive.  
Reference |  <https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers/X-Frame-Options>  
CWE Id | [1021](https://cwe.mitre.org/data/definitions/1021.html)  
WASC Id | 15  
Plugin Id | [10020](https://www.zaproxy.org/docs/alerts/10020/)  
  
Low | Cross Site Scripting Weakness (Persistent in JSON Response)  
---|---  
Description |  A XSS attack was found in a JSON response, this might leave content consumers vulnerable to attack if they don't appropriately handle the data (response).  
URL | <http://127.0.0.1:8080/api/course-units>  
Method | GET  
Parameter | name  
Attack | <script>alert(1);</script>  
Evidence |   
Other Info | Raised with LOW confidence as the Content-Type is not HTML.  
URL | <http://127.0.0.1:8080/api/courses>  
Method | GET  
Parameter | name  
Attack | <script>alert(1);</script>  
Evidence |   
Other Info | Raised with LOW confidence as the Content-Type is not HTML.  
URL | <http://127.0.0.1:8080/api/formations>  
Method | GET  
Parameter | name  
Attack | <script>alert(1);</script>  
Evidence |   
Other Info | Raised with LOW confidence as the Content-Type is not HTML.  
Instances | 3  
Solution |  Phase: Architecture and Design   
Use a vetted library or framework that does not allow this weakness to occur or provides constructs that make this weakness easier to avoid.   
Examples of libraries and frameworks that make it easier to generate properly encoded output include Microsoft's Anti-XSS library, the OWASP ESAPI Encoding module, and Apache Wicket.   
Phases: Implementation; Architecture and Design   
Understand the context in which your data will be used and the encoding that will be expected. This is especially important when transmitting data between different components, or when generating outputs that can contain multiple encodings at the same time, such as web pages or multi-part mail messages. Study all expected communication protocols and data representations to determine the required encoding strategies.   
For any data that will be output to another web page, especially any data that was received from external inputs, use the appropriate encoding on all non-alphanumeric characters.   
Consult the XSS Prevention Cheat Sheet for more details on the types of encoding and escaping that are needed.   
Phase: Architecture and Design   
For any security checks that are performed on the client side, ensure that these checks are duplicated on the server side, in order to avoid CWE-602. Attackers can bypass the client-side checks by modifying values after the checks have been performed, or by changing the client to remove the client-side checks entirely. Then, these modified values would be submitted to the server.   
If available, use structured mechanisms that automatically enforce the separation between data and code. These mechanisms may be able to provide the relevant quoting, encoding, and validation automatically, instead of relying on the developer to provide this capability at every point where output is generated.   
Phase: Implementation   
For every web page that is generated, use and specify a character encoding such as ISO-8859-1 or UTF-8. When an encoding is not specified, the web browser may choose a different encoding by guessing which encoding is actually being used by the web page. This can cause the web browser to treat certain sequences as special, opening up the client to subtle XSS attacks. See CWE-116 for more mitigations related to encoding/escaping.   
To help mitigate XSS attacks against the user's session cookie, set the session cookie to be HttpOnly. In browsers that support the HttpOnly feature (such as more recent versions of Internet Explorer and Firefox), this attribute can prevent the user's session cookie from being accessible to malicious client-side scripts that use document.cookie. This is not a complete solution, since HttpOnly is not supported by all browsers. More importantly, XMLHTTPRequest and other powerful browser technologies provide read access to HTTP headers, including the Set-Cookie header in which the HttpOnly flag is set.   
Assume all input is malicious. Use an "accept known good" input validation strategy, i.e., use an allow list of acceptable inputs that strictly conform to specifications. Reject any input that does not strictly conform to specifications, or transform it into something that does. Do not rely exclusively on looking for malicious or malformed inputs (i.e., do not rely on a deny list). However, deny lists can be useful for detecting potential attacks or determining which inputs are so malformed that they should be rejected outright.   
When performing input validation, consider all potentially relevant properties, including length, type of input, the full range of acceptable values, missing or extra inputs, syntax, consistency across related fields, and conformance to business rules. As an example of business rule logic, "boat" may be syntactically valid because it only contains alphanumeric characters, but it is not valid if you are expecting colors such as "red" or "blue."   
Ensure that you perform input validation at well-defined interfaces within the application. This will help protect the application even if a component is reused or moved elsewhere.   
  
Reference |  <https://owasp.org/www-community/attacks/xss/>   
<https://cwe.mitre.org/data/definitions/79.html>  
CWE Id | [79](https://cwe.mitre.org/data/definitions/79.html)  
WASC Id | 8  
Plugin Id | [40014](https://www.zaproxy.org/docs/alerts/40014/)  
  
Low | Timestamp Disclosure - Unix  
---|---  
Description |  A timestamp was disclosed by the application/web server. - Unix  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/react-dom_client.js?v=8984d0f9>  
Method | GET  
Parameter |   
Attack |   
Evidence | 2080374784  
Other Info | 2080374784, which evaluates to: 2035-12-04 09:53:04.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/styled-B9WvChoM.js?v=8984d0f9>  
Method | GET  
Parameter |   
Attack |   
Evidence | 1540483477  
Other Info | 1540483477, which evaluates to: 2018-10-25 16:04:37.  
Instances | 2  
Solution |  Manually confirm that the timestamp data is not sensitive, and that the data cannot be aggregated to disclose exploitable patterns.  
Reference |  <https://cwe.mitre.org/data/definitions/200.html>  
CWE Id | [497](https://cwe.mitre.org/data/definitions/497.html)  
WASC Id | 13  
Plugin Id | [10096](https://www.zaproxy.org/docs/alerts/10096/)  
  
Low | X-Content-Type-Options Header Missing  
---|---  
Description |  The Anti-MIME-Sniffing header X-Content-Type-Options was not set to 'nosniff'. This allows older versions of Internet Explorer and Chrome to perform MIME-sniffing on the response body, potentially causing the response body to be interpreted and displayed as a content type other than the declared content type. Current (early 2014) and legacy versions of Firefox will use the declared content type (if one is set), rather than performing MIME-sniffing.  
URL | <http://127.0.0.1:5173>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/403>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/?token=mnQDWJo95O4e>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/@react-refresh>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/@vite>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/@vite/client>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/academic-skills>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/admin>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/admin/academics>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/admin/users>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/dashboard>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/favicon.svg>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/formations>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/formations/1>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/formations/new>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/login>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/me>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/me/activities>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/me/goals>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/me/history>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/me/portfolio>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/me/profile>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/me/profile/edit>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/@mui_icons-material_Add.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/@mui_icons-material_ArrowBack.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/@mui_icons-material_Dashboard.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/@mui_icons-material_DeleteOutlined.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/@mui_icons-material_Description.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/@mui_icons-material_DescriptionOutlined.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/@mui_icons-material_EditOutlined.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/@mui_icons-material_Flag.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/@mui_icons-material_FlagOutlined.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/@mui_icons-material_Grading.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/@mui_icons-material_Groups.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/@mui_icons-material_History.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/@mui_icons-material_HistoryOutlined.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/@mui_icons-material_InboxOutlined.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/@mui_icons-material_Logout.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/@mui_icons-material_ManageAccounts.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/@mui_icons-material_Menu.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/@mui_icons-material_MenuBook.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/@mui_icons-material_People.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/@mui_icons-material_Person.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/@mui_icons-material_PictureAsPdfOutlined.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/@mui_icons-material_School.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/@mui_material.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/@mui_material_styles.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/axios.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/createSvgIcon-C1sxbb9T.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/jsx-runtime-CqwAFzjk.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/react-C__Dg_qk.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/react-dom-DU_gyBwv.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/react-dom_client.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/react-router-dom.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/react.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/react_jsx-dev-runtime.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/rolldown-runtime-Bk_YeHJf.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/styled-B9WvChoM.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/styles-_gIqnVmR.js?v=8984d0f9>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/@fontsource>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/@fontsource/inter>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/@fontsource/inter/400.css>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/@fontsource/inter/500.css>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/@fontsource/inter/600.css>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/@fontsource/inter/700.css>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/@fontsource/inter/files>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/@fontsource/inter/files/inter-latin-400-normal.woff2>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/@fontsource/inter/files/inter-latin-500-normal.woff2>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/@fontsource/inter/files/inter-latin-600-normal.woff2>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/@fontsource/inter/files/inter-latin-700-normal.woff2>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/vite>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/vite/dist>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/vite/dist/client>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/node_modules/vite/dist/client/env.mjs>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/robots.txt>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/sitemap.xml>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/api>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/api/academicApi.js>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/api/authApi.js>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/api/axiosClient.js>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/api/competencyApi.js>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/api/formationApi.js>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/api/goalApi.js>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/api/onboardingApi.js>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/api/statsApi.js>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/api/studentApi.js>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/api/userApi.js>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/api/workspaceApi.js>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/App.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/components>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/components/CompetencyMap.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/components/GroupAdjustment.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/components/Layout.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/components/ProfileCompetencies.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/components/ProfileGoals.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/components/RequireOnboarding.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/components/RequireRole.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/components/ToastProvider.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/components/ui>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/components/ui/ConfirmDialog.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/components/ui/DataTable.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/components/ui/EmptyState.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/components/ui/ErrorState.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/components/ui/FormField.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/components/ui/PageSkeleton.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/components/ui/StatusChip.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/context>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/context/AuthContext.js>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/context/AuthProvider.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/context/ToastContext.js>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/hooks>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/hooks/useCurrentUser.js>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/hooks/useFetch.js>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/hooks/useToast.js>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/index.css>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/main.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/navigation.js>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/pages>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/pages/AcademicHistory.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/pages/AcademicManagement.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/pages/CourseSkillManagement.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/pages/Dashboard.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/pages/Forbidden.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/pages/FormationDetail.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/pages/FormationHistory.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/pages/FormationResults.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/pages/FormationWizard.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/pages/Goals.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/pages/Login.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/pages/NotFound.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/pages/Onboarding.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/pages/Portfolio.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/pages/StudentForm.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/pages/StudentList.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/pages/StudentProfile.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/pages/StudentWorkspace.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/pages/UserManagement.jsx>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/theme>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/theme/theme.js>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/utils>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/utils/formationHistory.js>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/utils/formationResults.js>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/src/utils/formationWizard.js>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/students>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/students/1>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/students/1/edit>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/students/1/goals>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/students/1/history>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/students/1/portfolio>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/students/1/profile>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
URL | <http://127.0.0.1:5173/students/new>  
Method | GET  
Parameter | x-content-type-options  
Attack |   
Evidence |   
Other Info | This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type. At "High" threshold this scan rule will not alert on client or server error responses.  
Instances | 154  
Solution |  Ensure that the application/web server sets the Content-Type header appropriately, and that it sets the X-Content-Type-Options header to 'nosniff' for all web pages.   
If possible, ensure that the end user uses a standards-compliant and modern web browser that does not perform MIME-sniffing at all, or that can be directed by the web application/web server to not perform MIME-sniffing.  
Reference |  <https://learn.microsoft.com/en-us/previous-versions/windows/internet-explorer/ie-developer/compatibility/gg622941(v=vs.85)>   
<https://owasp.org/www-community/Security_Headers>  
CWE Id | [693](https://cwe.mitre.org/data/definitions/693.html)  
WASC Id | 15  
Plugin Id | [10021](https://www.zaproxy.org/docs/alerts/10021/)  
  
Informational | Authentication Request Identified  
---|---  
Description |  The given request has been identified as an authentication request. The 'Other Info' field contains a set of key=value lines which identify any relevant fields. If the request is in a context which has an Authentication Method set to "Auto-Detect" then this rule will change the authentication to match the request identified.  
URL | <http://127.0.0.1:8080/api/users>  
Method | POST  
Parameter | email  
Attack |   
Evidence | password  
Other Info | userParam=email userValue=bad.1796594002601@example.com passwordParam=password  
URL | <http://127.0.0.1:8080/api/users>  
Method | POST  
Parameter | email  
Attack |   
Evidence | password  
Other Info | userParam=email userValue=nostudent.1796594002601@example.com passwordParam=password  
URL | <http://127.0.0.1:8080/api/users>  
Method | POST  
Parameter | email  
Attack |   
Evidence | password  
Other Info | userParam=email userValue=student.account.1796594002601@example.com passwordParam=password  
URL | <http://127.0.0.1:8080/api/users>  
Method | POST  
Parameter | email  
Attack |   
Evidence | password  
Other Info | userParam=email userValue=teacher.1796594002601@example.com passwordParam=password  
URL | <http://127.0.0.1:5173/api/auth/login>  
Method | POST  
Parameter | email  
Attack |   
Evidence | password  
Other Info | userParam=email userValue=admin@example.com passwordParam=password referer=http://127.0.0.1:5173/login  
URL | <http://127.0.0.1:5173/api/auth/login>  
Method | POST  
Parameter | email  
Attack |   
Evidence | password  
Other Info | userParam=email userValue=student@example.com passwordParam=password referer=http://127.0.0.1:5173/login  
URL | <http://127.0.0.1:5173/api/auth/login>  
Method | POST  
Parameter | email  
Attack |   
Evidence | password  
Other Info | userParam=email userValue=teacher@example.com passwordParam=password referer=http://127.0.0.1:5173/login  
URL | <http://127.0.0.1:8080/api/auth/login>  
Method | POST  
Parameter | email  
Attack |   
Evidence | password  
Other Info | userParam=email userValue=admin@example.com passwordParam=password  
URL | <http://127.0.0.1:8080/api/auth/login>  
Method | POST  
Parameter | email  
Attack |   
Evidence | password  
Other Info | userParam=email userValue=student.account.1796594002601@example.com passwordParam=password  
URL | <http://127.0.0.1:8080/api/auth/login>  
Method | POST  
Parameter | email  
Attack |   
Evidence | password  
Other Info | userParam=email userValue=teacher.1796594002601@example.com passwordParam=password  
Instances | 10  
Solution |  This is an informational alert rather than a vulnerability and so there is nothing to fix.  
Reference |  <https://www.zaproxy.org/docs/desktop/addons/authentication-helper/auth-req-id/>  
CWE Id |   
WASC Id |   
Plugin Id | [10111](https://www.zaproxy.org/docs/alerts/10111/)  
  
Informational | Information Disclosure - Sensitive Information in URL  
---|---  
Description |  The request appeared to contain sensitive information leaked in the URL. This can violate PCI and most organizational compliance policies. You can configure the list of strings for this check to add or remove values specific to your environment.  
URL | <http://127.0.0.1:5173/?token=mnQDWJo95O4e>  
Method | GET  
Parameter | token  
Attack |   
Evidence | token  
Other Info | The URL contains potentially sensitive information. The following string was found via the pattern: token token  
Instances | 1  
Solution |  Do not pass sensitive information in URIs.  
Reference |   
CWE Id | [598](https://cwe.mitre.org/data/definitions/598.html)  
WASC Id | 13  
Plugin Id | [10024](https://www.zaproxy.org/docs/alerts/10024/)  
  
Informational | Information Disclosure - Suspicious Comments  
---|---  
Description |  The response appears to contain suspicious comments which may help an attacker.  
URL | <http://127.0.0.1:5173/@react-refresh>  
Method | GET  
Parameter |   
Attack |   
Evidence | from  
Other Info | The following pattern was used: \bFROM\b and was detected in likely comment: "// A fiber's tag is derived from the kind of its type (a plain function", see evidence field for the suspicious comment/snippet.  
URL | <http://127.0.0.1:5173/@vite/client>  
Method | GET  
Parameter |   
Attack |   
Evidence | from  
Other Info | The following pattern was used: \bFROM\b and was detected in likely comment: "/** * Plugins that use 'virtual modules' (e.g. for helper functions), prefix the * module ID with `\0`, a convention from the ro", see evidence field for the suspicious comment/snippet.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/@mui_material.js?v=8984d0f9>  
Method | GET  
Parameter |   
Attack |   
Evidence | from  
Other Info | The following pattern was used: \bFROM\b and was detected in likely comment: "// Starting from a specific document", see evidence field for the suspicious comment/snippet.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/axios.js?v=8984d0f9>  
Method | GET  
Parameter |   
Attack |   
Evidence | from  
Other Info | The following pattern was used: \bFROM\b and was detected in likely comment: "/** * Determine whether an inherited object must be treated as a shared-prototype * boundary. Cross-realm Object.prototype objec", see evidence field for the suspicious comment/snippet.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/createSvgIcon-C1sxbb9T.js?v=8984d0f9>  
Method | GET  
Parameter |   
Attack |   
Evidence | from  
Other Info | The following pattern was used: \bFROM\b and was detected in likely comment: "/** * Compose classes from multiple sources. * * @example * ```tsx * const slots = { * root: ['root', 'primary'], * label: ['l", see evidence field for the suspicious comment/snippet.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/react-C__Dg_qk.js?v=8984d0f9>  
Method | GET  
Parameter |   
Attack |   
Evidence | debug  
Other Info | The following pattern was used: \bDEBUG\b and was detected in likely comment: "//react.dev/link/invalid-hook-call for tips about how to debug and fix this problem.");", see evidence field for the suspicious comment/snippet.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/react-dom-DU_gyBwv.js?v=8984d0f9>  
Method | GET  
Parameter |   
Attack |   
Evidence | debug  
Other Info | The following pattern was used: \bDEBUG\b and was detected in likely comment: "//react.dev/link/invalid-hook-call for tips about how to debug and fix this problem.");", see evidence field for the suspicious comment/snippet.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/react-dom_client.js?v=8984d0f9>  
Method | GET  
Parameter |   
Attack |   
Evidence | from  
Other Info | The following pattern was used: \bFROM\b and was detected in likely comment: "//react.dev/link/attribute-behavior ", props, type) : 1 < unknownProps.length && console.error("Invalid values for props %s on <", see evidence field for the suspicious comment/snippet.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/react-router-dom.js?v=8984d0f9>  
Method | GET  
Parameter |   
Attack |   
Evidence | from  
Other Info | The following pattern was used: \bFROM\b and was detected in likely comment: "/** * Access a value from the context. If no value has been set for the context, * it will return the context's `defaultValue`", see evidence field for the suspicious comment/snippet.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/styled-B9WvChoM.js?v=8984d0f9>  
Method | GET  
Parameter |   
Attack |   
Evidence | from  
Other Info | The following pattern was used: \bFROM\b and was detected in likely comment: "/** * Assigns props from one object to another. Focused on performance, only normal objects with no * prototype are supported. *", see evidence field for the suspicious comment/snippet.  
URL | <http://127.0.0.1:5173/node_modules/.vite/deps/styles-_gIqnVmR.js?v=8984d0f9>  
Method | GET  
Parameter |   
Attack |   
Evidence | user  
Other Info | The following pattern was used: \bUSER\b and was detected in likely comment: "/** * The node (provided as string) used to attach the color-scheme attribute. * * Requires a static value, do not derive fro", see evidence field for the suspicious comment/snippet.  
URL | <http://127.0.0.1:5173/src/api/statsApi.js>  
Method | GET  
Parameter |   
Attack |   
Evidence | ADMIN  
Other Info | The following pattern was used: \bADMIN\b and was detected in likely comment: "// numbers for the dashboard cards (ADMIN and TEACHER)", see evidence field for the suspicious comment/snippet.  
URL | <http://127.0.0.1:5173/src/api/userApi.js>  
Method | GET  
Parameter |   
Attack |   
Evidence | ADMIN  
Other Info | The following pattern was used: \bADMIN\b and was detected in likely comment: "// user accounts (ADMIN only)", see evidence field for the suspicious comment/snippet.  
URL | <http://127.0.0.1:5173/src/components/GroupAdjustment.jsx>  
Method | GET  
Parameter |   
Attack |   
Evidence | from  
Other Info | The following pattern was used: \bFROM\b and was detected in likely comment: "// between groups. The groups come from the saved formation; after a change", see evidence field for the suspicious comment/snippet.  
URL | <http://127.0.0.1:5173/src/components/Layout.jsx>  
Method | GET  
Parameter |   
Attack |   
Evidence | from  
Other Info | The following pattern was used: \bFROM\b and was detected in likely comment: "//Grab the routing tools we need from React Router", see evidence field for the suspicious comment/snippet.  
URL | <http://127.0.0.1:5173/src/components/ui/FormField.jsx>  
Method | GET  
Parameter |   
Attack |   
Evidence | select  
Other Info | The following pattern was used: \bSELECT\b and was detected in likely comment: "// a labelled text input; any other prop (type, value, onChange, select, children...)", see evidence field for the suspicious comment/snippet.  
URL | <http://127.0.0.1:5173/src/components/ui/StatusChip.jsx>  
Method | GET  
Parameter |   
Attack |   
Evidence | from  
Other Info | The following pattern was used: \bFROM\b and was detected in likely comment: "// colours come from the palette in docs/ui-decisions.md:", see evidence field for the suspicious comment/snippet.  
URL | <http://127.0.0.1:5173/src/context/AuthProvider.jsx>  
Method | GET  
Parameter |   
Attack |   
Evidence | user  
Other Info | The following pattern was used: \bUSER\b and was detected in likely comment: "// Restore the authenticated user after refreshing.", see evidence field for the suspicious comment/snippet.  
URL | <http://127.0.0.1:5173/src/navigation.js>  
Method | GET  
Parameter |   
Attack |   
Evidence | from  
Other Info | The following pattern was used: \bFROM\b and was detected in likely comment: "// breadcrumbs are built from the URL. Numeric ids are skipped so no raw id is shown.", see evidence field for the suspicious comment/snippet.  
URL | <http://127.0.0.1:5173/src/pages/AcademicHistory.jsx>  
Method | GET  
Parameter |   
Attack |   
Evidence | from  
Other Info | The following pattern was used: \bFROM\b and was detected in likely comment: "// Grab the state hook from React", see evidence field for the suspicious comment/snippet.  
URL | <http://127.0.0.1:5173/src/pages/FormationDetail.jsx>  
Method | GET  
Parameter |   
Attack |   
Evidence | from  
Other Info | The following pattern was used: \bFROM\b and was detected in likely comment: "// Shows a saved formation. The groups are read from the database,", see evidence field for the suspicious comment/snippet.  
URL | <http://127.0.0.1:5173/src/pages/FormationResults.jsx>  
Method | GET  
Parameter |   
Attack |   
Evidence | from  
Other Info | The following pattern was used: \bFROM\b and was detected in likely comment: "// `saved` is true when the result was loaded from the formation history.", see evidence field for the suspicious comment/snippet.  
URL | <http://127.0.0.1:5173/src/pages/Goals.jsx>  
Method | GET  
Parameter |   
Attack |   
Evidence | from  
Other Info | The following pattern was used: \bFROM\b and was detected in likely comment: "// competency scores go from 0 to 1; a self-assessment level n is stored as n / 3", see evidence field for the suspicious comment/snippet.  
URL | <http://127.0.0.1:5173/src/pages/StudentForm.jsx>  
Method | GET  
Parameter |   
Attack |   
Evidence | from  
Other Info | The following pattern was used: \bFROM\b and was detected in likely comment: "// import the routing tools we need from React Router", see evidence field for the suspicious comment/snippet.  
URL | <http://127.0.0.1:5173/src/pages/StudentList.jsx>  
Method | GET  
Parameter |   
Attack |   
Evidence | from  
Other Info | The following pattern was used: \bFROM\b and was detected in likely comment: "// the page title comes from the app shell, so there is no <h1> here", see evidence field for the suspicious comment/snippet.  
URL | <http://127.0.0.1:5173/src/utils/formationHistory.js>  
Method | GET  
Parameter |   
Attack |   
Evidence | from  
Other Info | The following pattern was used: \bFROM\b and was detected in likely comment: "// from the student list are added from the formation itself.", see evidence field for the suspicious comment/snippet.  
Instances | 26  
Solution |  Remove all comments that return information that may help an attacker and fix any underlying problems they refer to.  
Reference |   
CWE Id | [615](https://cwe.mitre.org/data/definitions/615.html)  
WASC Id | 13  
Plugin Id | [10027](https://www.zaproxy.org/docs/alerts/10027/)  
  
Informational | Modern Web Application  
---|---  
Description |  The application appears to be a modern web application. If you need to explore it automatically then the Ajax Spider may well be more effective than the standard one.  
URL | <http://127.0.0.1:5173>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/403>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/?token=mnQDWJo95O4e>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/@vite>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/academic-skills>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/admin>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/admin/academics>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/admin/users>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/dashboard>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/formations>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/formations/1>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/formations/new>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/login>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/me>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/me/activities>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/me/goals>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/me/history>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/me/portfolio>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/me/profile>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/me/profile/edit>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/node_modules>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/node_modules/.vite>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/node_modules/@fontsource>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/node_modules/@fontsource/inter/files>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/node_modules/vite/dist>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/node_modules/vite/dist/client>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/robots.txt>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/sitemap.xml>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/src>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/src/api>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/src/components>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/src/components/ui>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/src/context>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/src/hooks>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/src/pages>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/src/theme>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/src/utils>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/students>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/students/1>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/students/1/edit>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/students/1/goals>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/students/1/history>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/students/1/portfolio>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/students/1/profile>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
URL | <http://127.0.0.1:5173/students/new>  
Method | GET  
Parameter |   
Attack |   
Evidence | <script type="module">import { injectIntoGlobalHook } from "/@react-refresh"; injectIntoGlobalHook(window); window.$RefreshReg$ = () => {}; window.$RefreshSig$ = () => (type) => type;</script>  
Other Info | No links have been found while there are scripts, which is an indication that this is a modern web application.  
Instances | 45  
Solution |  This is an informational alert and so no changes are required.  
Reference |   
CWE Id |   
WASC Id |   
Plugin Id | [10109](https://www.zaproxy.org/docs/alerts/10109/)  
  
Informational | Session Management Response Identified  
---|---  
Description |  The given response has been identified as containing a session management token. The 'Other Info' field contains a set of header tokens that can be used in the Header Based Session Management Method. If the request is in a context which has a Session Management Method set to "Auto-Detect" then this rule will change the session management to use the tokens identified.  
URL | <http://127.0.0.1:5173/api/auth/login>  
Method | POST  
Parameter | token  
Attack |   
Evidence | [redacted token]  
Other Info |  json:token  
URL | <http://127.0.0.1:5173/api/auth/login>  
Method | POST  
Parameter | token  
Attack |   
Evidence | [redacted token]  
Other Info |  json:token  
URL | <http://127.0.0.1:5173/api/auth/login>  
Method | POST  
Parameter | token  
Attack |   
Evidence | [redacted token]  
Other Info |  json:token  
URL | <http://127.0.0.1:8080/api/auth/login>  
Method | POST  
Parameter | token  
Attack |   
Evidence | [redacted token]  
Other Info |  json:token  
URL | <http://127.0.0.1:8080/api/auth/login>  
Method | POST  
Parameter | token  
Attack |   
Evidence | [redacted token]  
Other Info |  json:token  
URL | <http://127.0.0.1:8080/api/auth/login>  
Method | POST  
Parameter | token  
Attack |   
Evidence | [redacted token]  
Other Info |  json:token  
URL | <http://127.0.0.1:5173/api/auth/login>  
Method | GET  
Parameter | token  
Attack |   
Evidence | [redacted token]  
Other Info |  json:token  
Instances | 7  
Solution |  This is an informational alert rather than a vulnerability and so there is nothing to fix.  
Reference |  <https://www.zaproxy.org/docs/desktop/addons/authentication-helper/session-mgmt-id>  
CWE Id |   
WASC Id |   
Plugin Id | [10112](https://www.zaproxy.org/docs/alerts/10112/)  
  
Informational | User Agent Fuzzer  
---|---  
Description |  Check for differences in response based on fuzzed User Agent (eg. mobile sites, access as a Search Engine Crawler). Compares the response statuscode and the hashcode of the response body with the original response.  
URL | <http://127.0.0.1:8080/api/students/25/goals/2>  
Method | DELETE  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals/2>  
Method | DELETE  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals/2>  
Method | DELETE  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals/2>  
Method | DELETE  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals/2>  
Method | DELETE  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals/2>  
Method | DELETE  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals/2>  
Method | DELETE  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals/2>  
Method | DELETE  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals/2>  
Method | DELETE  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals/2>  
Method | DELETE  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals/2>  
Method | DELETE  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals/2>  
Method | DELETE  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080>  
Method | GET  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin>  
Method | GET  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/courses>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/courses>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/courses>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/courses>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/courses>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/courses>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/courses>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/courses>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/courses>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/courses>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/courses>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/courses>  
Method | GET  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/courses/2>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/courses/2>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/courses/2>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/courses/2>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/courses/2>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/courses/2>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/courses/2>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/courses/2>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/courses/2>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/courses/2>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/courses/2>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/courses/2>  
Method | GET  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/students>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/students>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/students>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/students>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/students>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/students>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/students>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/students>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/students>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/students>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/students>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/students>  
Method | GET  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/students/25>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/students/25>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/students/25>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/students/25>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/students/25>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/students/25>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/students/25>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/students/25>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/students/25>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/students/25>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/students/25>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/students/25>  
Method | GET  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/teachers/5>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/teachers/5>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/teachers/5>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/teachers/5>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/teachers/5>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/teachers/5>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/teachers/5>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/teachers/5>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/teachers/5>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/teachers/5>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/teachers/5>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/academic-admin/teachers/5>  
Method | GET  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units>  
Method | GET  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/courses>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/courses>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/courses>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/courses>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/courses>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/courses>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/courses>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/courses>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/courses>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/courses>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/courses>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/courses>  
Method | GET  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations>  
Method | GET  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2>  
Method | GET  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups>  
Method | GET  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students>  
Method | GET  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25>  
Method | GET  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/academic-records>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/academic-records>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/academic-records>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/academic-records>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/academic-records>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/academic-records>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/academic-records>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/academic-records>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/academic-records>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/academic-records>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/academic-records>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/academic-records>  
Method | GET  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals>  
Method | GET  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users>  
Method | GET  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users/5>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users/5>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users/5>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users/5>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users/5>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users/5>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users/5>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users/5>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users/5>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users/5>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users/5>  
Method | GET  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users/5>  
Method | GET  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/auth/login>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/auth/login>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/auth/login>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/auth/login>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/auth/login>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/auth/login>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/auth/login>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/auth/login>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/auth/login>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/auth/login>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/auth/login>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/auth/login>  
Method | POST  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units>  
Method | POST  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units/7/skills>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units/7/skills>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units/7/skills>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units/7/skills>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units/7/skills>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units/7/skills>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units/7/skills>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units/7/skills>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units/7/skills>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units/7/skills>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units/7/skills>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/course-units/7/skills>  
Method | POST  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/courses>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/courses>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/courses>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/courses>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/courses>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/courses>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/courses>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/courses>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/courses>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/courses>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/courses>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/courses>  
Method | POST  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations>  
Method | POST  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/generate>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/generate>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/generate>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/generate>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/generate>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/generate>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/generate>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/generate>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/generate>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/generate>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/generate>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/generate>  
Method | POST  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups/move>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups/move>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups/move>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups/move>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups/move>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups/move>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups/move>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups/move>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups/move>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups/move>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups/move>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups/move>  
Method | POST  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups/swap>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups/swap>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups/swap>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups/swap>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups/swap>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups/swap>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups/swap>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups/swap>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups/swap>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups/swap>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups/swap>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/formations/2/groups/swap>  
Method | POST  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students>  
Method | POST  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/academic-records>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/academic-records>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/academic-records>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/academic-records>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/academic-records>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/academic-records>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/academic-records>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/academic-records>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/academic-records>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/academic-records>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/academic-records>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/academic-records>  
Method | POST  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/goals>  
Method | POST  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/onboarding>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/onboarding>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/onboarding>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/onboarding>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/onboarding>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/onboarding>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/onboarding>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/onboarding>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/onboarding>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/onboarding>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/onboarding>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25/onboarding>  
Method | POST  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users>  
Method | POST  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/users>  
Method | POST  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25>  
Method | PUT  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25>  
Method | PUT  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 7.0; Windows NT 6.0)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25>  
Method | PUT  
Parameter | Header User-Agent  
Attack | Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25>  
Method | PUT  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Trident/7.0; rv:11.0) like Gecko  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25>  
Method | PUT  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/75.0.3739.0 Safari/537.36 Edg/75.0.109.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25>  
Method | PUT  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25>  
Method | PUT  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:93.0) Gecko/20100101 Firefox/91.0  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25>  
Method | PUT  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25>  
Method | PUT  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (compatible; Yahoo! Slurp; http://help.yahoo.com/help/us/ysearch/slurp)  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25>  
Method | PUT  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; CPU iPhone OS 8_0_2 like Mac OS X) AppleWebKit/600.1.4 (KHTML, like Gecko) Version/8.0 Mobile/12A366 Safari/600.1.4  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25>  
Method | PUT  
Parameter | Header User-Agent  
Attack | Mozilla/5.0 (iPhone; U; CPU iPhone OS 3_0 like Mac OS X; en-us) AppleWebKit/528.18 (KHTML, like Gecko) Version/4.0 Mobile/7A341 Safari/528.16  
Evidence |   
Other Info |   
URL | <http://127.0.0.1:8080/api/students/25>  
Method | PUT  
Parameter | Header User-Agent  
Attack | msnbot/1.1 (+http://search.msn.com/msnbot.htm)  
Evidence |   
Other Info |   
Instances | 396  
Solution |   
Reference |  <https://owasp.org/wstg>  
CWE Id |   
WASC Id |   
Plugin Id | [10104](https://www.zaproxy.org/docs/alerts/10104/)  
  
### Sequence Details

With the associated active scan results.
