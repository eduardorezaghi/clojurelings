(ns clojurelings.destructuring2
  (:require [clojure.test :refer [deftest is]]))

;; Associative destructuring pulls keys straight out of a map with
;; `{:keys [a b] :or {b default} :as original}`.

;; TODO: Use map destructuring with `:keys` and `:or` so `role` defaults to
;; `"user"` and returns `"<name> (<role>)"`.
(defn describe-user [___]
  (str name " (" role ")"))

;; TODO: Use `:as` to return the original map with `:described` added.
(defn tag-user [___]
  (assoc user :described (str name " (" role ")")))

;; Don't change the tests below!
(deftest map-destructuring-test
  (is (= "Ada (admin)" (describe-user {:name "Ada" :role "admin"})))
  (is (= "Bob (user)" (describe-user {:name "Bob"})))
  (is (= {:name "Bob" :described "Bob (user)"}
         (tag-user {:name "Bob"}))))
